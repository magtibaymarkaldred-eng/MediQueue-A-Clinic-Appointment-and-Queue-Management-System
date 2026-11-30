package mediqueue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;

import static mediqueue.MediQueueData.*;

/** SQLite storage for MediQueue (replaces the old mediqueue-data.txt / mediqueue-users.txt files). */
final class Database {
    static final Path DB_FILE = Paths.get("mediqueue.db");
    private static Connection conn;

    private Database() { }

    // ---------- connection + schema ----------
    private static synchronized Connection open() throws SQLException {
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection("jdbc:sqlite:" + DB_FILE.toAbsolutePath());
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA journal_mode=WAL");
                st.execute("PRAGMA foreign_keys=ON");
                st.execute("CREATE TABLE IF NOT EXISTS meta (key TEXT PRIMARY KEY, value INTEGER NOT NULL)");
                st.execute("CREATE TABLE IF NOT EXISTS accounts ("
                    + "username TEXT PRIMARY KEY, role TEXT NOT NULL CHECK (role IN ('admin','patient')),"
                    + "name TEXT NOT NULL, contact TEXT NOT NULL DEFAULT '', salt TEXT NOT NULL, hash TEXT NOT NULL)");
                st.execute("CREATE TABLE IF NOT EXISTS patients ("
                    + "id TEXT PRIMARY KEY, name TEXT NOT NULL, age TEXT, gender TEXT, contact TEXT, last_visit TEXT)");
                st.execute("CREATE TABLE IF NOT EXISTS appointments ("
                    + "id TEXT PRIMARY KEY, patient TEXT NOT NULL, doctor TEXT NOT NULL,"
                    + "appt_date TEXT NOT NULL, appt_time TEXT NOT NULL, status TEXT NOT NULL)");
                st.execute("CREATE INDEX IF NOT EXISTS idx_appt_slot ON appointments(doctor, appt_date, appt_time)");
                st.execute("CREATE TABLE IF NOT EXISTS queue ("
                    + "seq INTEGER PRIMARY KEY AUTOINCREMENT, patient TEXT NOT NULL, doctor TEXT NOT NULL,"
                    + "status TEXT NOT NULL, appt_date TEXT NOT NULL, appt_time TEXT NOT NULL)");
                st.execute("CREATE TABLE IF NOT EXISTS schedules ("
                    + "id INTEGER PRIMARY KEY, doctor TEXT NOT NULL, sched_date TEXT NOT NULL,"
                    + "slots TEXT NOT NULL, available INTEGER NOT NULL)");
            }
        }
        return conn;
    }

    private static boolean isEmpty(Connection c, String table) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    // ---------- accounts ----------
    static synchronized void loadAccounts() {
        ACCOUNTS.clear();
        try {
            Connection c = open();
            if (isEmpty(c, "accounts")) importLegacyAccounts();
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT username, role, name, contact, salt, hash FROM accounts ORDER BY rowid")) {
                while (rs.next())
                    ACCOUNTS.put(rs.getString(1).toLowerCase(), new Account(rs.getString(1), rs.getString(2),
                        rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6)));
            }
        } catch (SQLException e) {
            System.err.println("Could not read accounts: " + e.getMessage());
        }
    }

    static synchronized void saveAccounts() {
        try {
            Connection c = open();
            c.setAutoCommit(false);
            try (Statement st = c.createStatement();
                 PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO accounts(username, role, name, contact, salt, hash) VALUES (?,?,?,?,?,?)")) {
                st.executeUpdate("DELETE FROM accounts");
                for (Account a : ACCOUNTS.values()) {
                    ps.setString(1, a.username); ps.setString(2, a.role); ps.setString(3, a.name);
                    ps.setString(4, a.contact); ps.setString(5, a.salt); ps.setString(6, a.hash);
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
            finally { c.setAutoCommit(true); }
        } catch (SQLException e) {
            System.err.println("Could not save accounts: " + e.getMessage());
        }
    }

    // ---------- clinic data ----------
    static synchronized void loadData() throws SQLException {
        Connection c = open();
        if (isEmpty(c, "appointments") && isEmpty(c, "patients") && isEmpty(c, "schedules")) importLegacyData();
        try (Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT key, value FROM meta")) {
                while (rs.next()) {
                    if (rs.getString(1).equals("apptSeq")) apptSeq = rs.getInt(2);
                    else if (rs.getString(1).equals("schedSeq")) schedSeq = rs.getInt(2);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT id, patient, doctor, appt_date, appt_time, status FROM appointments ORDER BY rowid")) {
                while (rs.next()) {
                    Appt a = new Appt();
                    a.id = rs.getString(1); a.patient = rs.getString(2); a.doc = rs.getString(3);
                    a.date = LocalDate.parse(rs.getString(4)); a.time = LocalTime.parse(rs.getString(5)); a.status = rs.getString(6);
                    APPTS.add(a);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT patient, doctor, status, appt_date, appt_time FROM queue ORDER BY seq")) {
                while (rs.next())
                    QUEUE.add(new QEntry(rs.getString(1), rs.getString(2), rs.getString(3),
                        LocalDate.parse(rs.getString(4)), LocalTime.parse(rs.getString(5))));
            }
            try (ResultSet rs = st.executeQuery("SELECT id, name, age, gender, contact, last_visit FROM patients ORDER BY rowid")) {
                while (rs.next())
                    PATS.add(pat(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6)));
            }
            try (ResultSet rs = st.executeQuery("SELECT id, doctor, sched_date, slots, available FROM schedules ORDER BY rowid")) {
                while (rs.next()) {
                    Sched s = new Sched();
                    s.id = rs.getInt(1); s.doc = rs.getString(2); s.date = LocalDate.parse(rs.getString(3));
                    s.slots = rs.getString(4); s.ok = rs.getInt(5) != 0;
                    SCHEDS.add(s);
                }
            }
        }
    }

    /** Writes the whole clinic state in ONE transaction, so a crash can never leave half-saved data. */
    static synchronized void saveData() {
        try {
            Connection c = open();
            c.setAutoCommit(false);
            try {
                try (Statement st = c.createStatement()) {
                    st.executeUpdate("DELETE FROM appointments");
                    st.executeUpdate("DELETE FROM queue");
                    st.executeUpdate("DELETE FROM patients");
                    st.executeUpdate("DELETE FROM schedules");
                    st.executeUpdate("DELETE FROM meta");
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO meta(key, value) VALUES (?,?)")) {
                    ps.setString(1, "apptSeq"); ps.setInt(2, apptSeq); ps.addBatch();
                    ps.setString(1, "schedSeq"); ps.setInt(2, schedSeq); ps.addBatch();
                    ps.executeBatch();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO appointments(id, patient, doctor, appt_date, appt_time, status) VALUES (?,?,?,?,?,?)")) {
                    for (Appt a : APPTS) {
                        ps.setString(1, a.id); ps.setString(2, a.patient); ps.setString(3, a.doc);
                        ps.setString(4, a.date.toString()); ps.setString(5, a.time.toString()); ps.setString(6, a.status);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO queue(patient, doctor, status, appt_date, appt_time) VALUES (?,?,?,?,?)")) {
                    for (QEntry q : QUEUE) {
                        ps.setString(1, q.name); ps.setString(2, q.doc); ps.setString(3, q.status);
                        ps.setString(4, q.date.toString()); ps.setString(5, q.time.toString());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO patients(id, name, age, gender, contact, last_visit) VALUES (?,?,?,?,?,?)")) {
                    for (Pat p : PATS) {
                        ps.setString(1, p.id); ps.setString(2, p.name); ps.setString(3, p.age);
                        ps.setString(4, p.gender); ps.setString(5, p.contact); ps.setString(6, p.visit);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO schedules(id, doctor, sched_date, slots, available) VALUES (?,?,?,?,?)")) {
                    for (Sched s : SCHEDS) {
                        ps.setInt(1, s.id); ps.setString(2, s.doc); ps.setString(3, s.date.toString());
                        ps.setString(4, s.slots); ps.setInt(5, s.ok ? 1 : 0);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
            finally { c.setAutoCommit(true); }
        } catch (SQLException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }

    // ---------- one-time import of the old text files ----------
    private static void importLegacyAccounts() {
        if (!Files.exists(USERS_FILE)) return;
        try {
            for (String line : Files.readAllLines(USERS_FILE, StandardCharsets.UTF_8)) {
                String[] p = line.split("\\|", -1);
                if (p.length == 6) ACCOUNTS.put(p[0].toLowerCase(), new Account(p[0], p[1], p[2], p[3], p[4], p[5]));
            }
            saveAccounts();
            System.out.println("Imported " + ACCOUNTS.size() + " accounts from " + USERS_FILE + " into " + DB_FILE);
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not import old accounts file: " + e.getMessage());
            ACCOUNTS.clear();
        }
    }

    private static void importLegacyData() {
        if (!Files.exists(DATA_FILE)) return;
        try {
            for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
                String[] f = line.split("\\|", -1);
                switch (f[0]) {
                    case "N": apptSeq = Integer.parseInt(f[1]); schedSeq = Integer.parseInt(f[2]); break;
                    case "A": {
                        Appt a = new Appt();
                        a.id = f[1]; a.patient = f[2]; a.doc = f[3];
                        a.date = LocalDate.parse(f[4]); a.time = LocalTime.parse(f[5]); a.status = f[6];
                        APPTS.add(a); break;
                    }
                    case "Q": if (f.length >= 6) QUEUE.add(new QEntry(f[1], f[2], f[3], LocalDate.parse(f[4]), LocalTime.parse(f[5]))); break;
                    case "P": PATS.add(pat(f[1], f[2], f[3], f[4], f[5], f[6])); break;
                    case "S": {
                        Sched s = new Sched();
                        s.id = Integer.parseInt(f[1]); s.doc = f[2]; s.date = LocalDate.parse(f[3]);
                        s.slots = f[4]; s.ok = Boolean.parseBoolean(f[5]);
                        SCHEDS.add(s); break;
                    }
                    default: break;
                }
            }
            saveData();
            System.out.println("Imported old data from " + DATA_FILE + " into " + DB_FILE);
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not import old data file: " + e.getMessage());
        } finally {
            // saveData() wrote the rows; clear memory so loadData() reads them back from the database once
            APPTS.clear(); QUEUE.clear(); PATS.clear(); SCHEDS.clear();
            apptSeq = 1000; schedSeq = 0;
        }
    }
}
