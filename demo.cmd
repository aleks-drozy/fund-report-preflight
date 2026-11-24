@echo off
rem The repo root is passed to Main, so a file given on the command line is found from the current folder.
java "%~dp0tools\JavaCheck.java" || exit /b 3
java "-Dpreflight.root=%~dp0." "%~dp0src\main\java\preflight\Main.java" %*
