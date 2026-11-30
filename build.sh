#!/bin/sh
# Builds both versions of MediQueue (needs JDK 17 or newer). The SQLite driver in lib/ is bundled into the jars.
cd "$(dirname "$0")" || exit 1
SQLITE=$(ls lib/sqlite-jdbc-*.jar | head -n 1)

rm -rf build && mkdir build || exit 1
javac --release 17 -encoding UTF-8 -cp "$SQLITE" -d build src/MediQueueData.java src/Database.java src/MediQueueService.java src/MediQueueWeb.java src/Json.java src/MediQueue.java || exit 1
(cd build && jar xf "../$SQLITE" org META-INF/services META-INF/versions) || exit 1

jar --create --file MediQueueWeb.jar --main-class mediqueue.MediQueueWeb -C build . web || exit 1
jar --create --file MediQueue.jar --main-class mediqueue.MediQueue -C build . || exit 1

echo
echo "Build complete."
echo "  Web version:     java -jar MediQueueWeb.jar"
echo "  Desktop version: java -jar MediQueue.jar"
