@rem archiew.bat runs archie in cmd and PowerShell, at the version archiew.properties names, as archiew does in
@rem a shell. A machine needs Java 25, and curl and certutil, which Windows brings. Behind a proxy,
@rem ARCHIEW_MIRROR names the machine's mirror of GitHub, with its trailing slash.

@if "%DEBUG%"=="" @echo off
setlocal EnableExtensions

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.\
set PROPERTIES=%DIRNAME%archiew.properties

if exist "%PROPERTIES%" goto readProperties
echo archiew: %PROPERTIES% is missing: archie wrapper writes it 1>&2
goto fail

:readProperties
set VERSION=
set SHA256=
set URL=
for /f "usebackq eol=# tokens=1,* delims==" %%a in ("%PROPERTIES%") do (
  if "%%a"=="version" set VERSION=%%b
  if "%%a"=="sha256" set SHA256=%%b
  if "%%a"=="url" set URL=%%b
)
if not "%VERSION%"=="" goto findJar
echo archiew: %PROPERTIES% names no version 1>&2
goto fail

:findJar
set JARS=%ARCHIEW_HOME%
if "%JARS%"=="" set JARS=%USERPROFILE%\.cache\archiew
set JAR=%JARS%\archie-%VERSION%.jar
if exist "%JAR%" goto check

@rem a line url= of the properties names the jar; without it the jar is on its release, on GitHub or the mirror
set MIRROR=%ARCHIEW_MIRROR%
if "%MIRROR%"=="" set MIRROR=https://github.com/
if "%URL%"=="" set URL=%MIRROR%Mathmagicians/solution-architecture-tools/releases/download/v%VERSION%/archie-%VERSION%.jar
if not exist "%JARS%" mkdir "%JARS%"
curl.exe -fsSL -o "%JAR%.part" "%URL%"
if %ERRORLEVEL% equ 0 goto downloaded
if exist "%JAR%.part" del "%JAR%.part"
echo archiew: no download of %URL% 1>&2
goto fail

:downloaded
move /y "%JAR%.part" "%JAR%" >NUL

:check
@rem the jar is checked on every run, and a jar that is not the one of the properties is never run.
@rem certutil prints the hash on its second line, on an older Windows with a space between the bytes
set GOT=
for /f "skip=1 tokens=* delims=" %%h in ('certutil -hashfile "%JAR%" SHA256') do if not defined GOT set GOT=%%h
set GOT=%GOT: =%
if not "%SHA256%"=="" goto compare
del "%JAR%"
echo archiew: %PROPERTIES% names no SHA-256, and archie %VERSION% is not run without: its jar has sha256=%GOT% 1>&2
goto fail

:compare
if /i "%GOT%"=="%SHA256%" goto findJava
del "%JAR%"
echo archiew: the jar of archie %VERSION% has the SHA-256 %GOT%, and %PROPERTIES% says %SHA256% 1>&2
goto fail

:findJava
set JAVA_EXE=java.exe
if not defined JAVA_HOME goto execute
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%\bin\java.exe

:execute
@rem endlocal takes effect after the line is parsed, so the java command still has its variables
endlocal & "%JAVA_EXE%" -jar "%JAR%" %* & call :exitWithErrorLevel
goto exitWithErrorLevel

:fail
"%COMSPEC%" /c exit 1

:exitWithErrorLevel
@rem "%COMSPEC%" /c exit lets the && and || of a caller see the code
"%COMSPEC%" /c exit %ERRORLEVEL%
