
@echo off
rem Builds both versions of MediQueue (needs JDK 17 or newer). The SQLite driver in lib\ is bundled into the jars.
cd /d "%~dp0"

if exist build rmdir /s /q build
mkdir build

for %%f in (lib\sqlite-jdbc-*.jar) do set SQLITE=%%f

javac --release 17 -encoding UTF-8 -cp "%SQLITE%" -d build src\MediQueueData.java src\Database.java src\MediQueueService.java src\MediQueueWeb.java src\Json.java src\MediQueue.java
if errorlevel 1 exit /b 1

pushd build
jar xf "..\%SQLITE%" org META-INF/services META-INF/versions
popd

jar --create --file MediQueueWeb.jar --main-class mediqueue.MediQueueWeb -C build . web
if errorlevel 1 exit /b 1

jar --create --file MediQueue.jar --main-class mediqueue.MediQueue -C build .
if errorlevel 1 exit /b 1

echo.
echo Build complete.
echo   Web version:     java -jar MediQueueWeb.jar
echo   Desktop version: java -jar MediQueue.jar
