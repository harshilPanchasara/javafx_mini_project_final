@echo off
cd /d %~dp0

javac --module-path lib/javafx-sdk-21.0.10/lib --add-modules javafx.controls,javafx.fxml -d . src/*.java

java --module-path lib/javafx-sdk-21.0.10/lib --add-modules javafx.controls,javafx.fxml Main

pause