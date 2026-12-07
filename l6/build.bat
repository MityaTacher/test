@echo off
rem Сборка проекта. Использование:  build.bat "C:\путь\к\apache-tomcat-9.x.x"
rem (или задайте переменную окружения TOMCAT_HOME)
chcp 65001 >nul
if not "%~1"=="" set "TOMCAT_HOME=%~1"
if "%TOMCAT_HOME%"=="" goto usage
if not exist "%TOMCAT_HOME%\lib\servlet-api.jar" goto usage

if exist build rmdir /s /q build
mkdir build\FontTextApp\WEB-INF\classes
xcopy /e /i /y /q src\main\webapp build\FontTextApp >nul

javac -encoding UTF-8 --release 11 -cp "%TOMCAT_HOME%\lib\servlet-api.jar" -d build\FontTextApp\WEB-INF\classes src\main\java\lab6\TextFragment.java src\main\java\lab6\TextService.java src\main\java\lab6\FontTextServlet.java
if errorlevel 1 goto fail

pushd build\FontTextApp
jar -cf ..\FontTextApp.war .
popd

echo.
echo Готово: build\FontTextApp.war
echo Скопируйте его в "%TOMCAT_HOME%\webapps" и запустите Tomcat.
goto end

:usage
echo Укажите папку Tomcat: build.bat "C:\путь\к\apache-tomcat-9.x.x"
goto end

:fail
echo Ошибка компиляции.

:end
