@echo off
rem The repo root is passed to Main, so a file given on the command line is found from the current folder.
rem The first run compiles the main sources once with javac, which comes with the JDK (no Maven, no network), into
rem target\demo-classes, and copies them to target\demo-sources. Later runs start from the compiled classes and
rem compile again only when a source file is newer than its copy, or new.
setlocal
set "src=%~dp0src\main\java"
set "out=%~dp0target\demo-classes"
set "copy=%~dp0target\demo-sources"
set "stale=1"
if exist "%out%\preflight\Main.class" if exist "%copy%\preflight\Main.java" (
    for /f %%n in ('xcopy "%src%" "%copy%" /D /L /E /I /Y ^| find /c /i ".java"') do if "%%n"=="0" set "stale=0"
)
if "%stale%"=="1" (
    java "%~dp0tools\JavaCheck.java" || exit /b 3
    if exist "%out%" rd /s /q "%out%"
    if exist "%copy%" rd /s /q "%copy%"
    javac --release 21 -encoding UTF-8 -d "%out%" -sourcepath "%src%" "%src%\preflight\Main.java" || exit /b 3
    xcopy "%src%" "%copy%" /E /I /Q /Y >nul || exit /b 3
)
java "-Dpreflight.root=%~dp0." -cp "%out%" preflight.Main %*
