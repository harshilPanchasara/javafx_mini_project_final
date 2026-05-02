@echo off
cd /d %~dp0

javac -encoding UTF-8 --release 17 --module-path lib/javafx-sdk-21.0.10/lib --add-modules javafx.controls,javafx.fxml -d . src/*.java

java --module-path lib/javafx-sdk-21.0.10/lib --add-modules javafx.controls,javafx.fxml Main

pause