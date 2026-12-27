@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0
@rem

@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  Gradle startup script for Windows
@rem
@rem ##########################################################################

setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.

set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%
set CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar
if exist "%CLASSPATH%" goto findJava
echo ERROR: Could not find gradle-wrapper.jar in gradle\wrapper. >&2
exit /b 1

:findJava
if defined JAVA_HOME goto useJavaHome
for %%i in (java.exe) do set JAVACMD=%%~$PATH:i
if not defined JAVACMD (
    echo ERROR: JAVA_HOME is not set and no java command could be found in your PATH. >&2
    exit /b 1
)
goto run

:useJavaHome
set JAVACMD=%JAVA_HOME%\bin\java.exe
if exist "%JAVACMD%" goto run
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME% >&2
exit /b 1

:run
"%JAVACMD%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
if %ERRORLEVEL% neq 0 exit /b %ERRORLEVEL%
