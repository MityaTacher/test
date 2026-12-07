@echo off
rem Сборка проекта. Использование:  build.bat "D:\apache-tomcat-9.0.123"
rem (или задайте переменную окружения TOMCAT_HOME)
chcp 65001 >nul
if not "%~1"=="" set "TOMCAT_HOME=%~1"
if "%TOMCAT_HOME%"=="" goto usage
if not exist "%TOMCAT_HOME%\lib\servlet-api.jar" goto usage
if not exist lib\jstl-1.2.jar goto nolib
if not exist lib\derby-10.17.1.0.jar goto nolib
if not exist lib\derbyshared-10.17.1.0.jar goto nolib

if exist build rmdir /s /q build
mkdir build\CurrencyApp\WEB-INF\classes
mkdir build\CurrencyApp\WEB-INF\lib
xcopy /e /i /y /q src\main\webapp build\CurrencyApp >nul
xcopy /e /i /y /q src\main\resources build\CurrencyApp\WEB-INF\classes >nul
copy /y lib\*.jar build\CurrencyApp\WEB-INF\lib\ >nul

javac -encoding UTF-8 --release 11 -cp "%TOMCAT_HOME%\lib\servlet-api.jar" -sourcepath src\main\java -d build\CurrencyApp\WEB-INF\classes src\main\java\lab7\web\AppContextListener.java src\main\java\lab7\web\EncodingFilter.java src\main\java\lab7\web\MainServlet.java
if errorlevel 1 goto fail

pushd build\CurrencyApp
jar -cf ..\CurrencyApp.war .
popd

echo.
echo Готово: build\CurrencyApp.war
echo Скопируйте его в "%TOMCAT_HOME%\webapps" и запустите Tomcat.
goto end

:usage
echo Укажите папку Tomcat: build.bat "D:\apache-tomcat-9.0.123"
goto end

:nolib
echo Не хватает jar-файлов в папке lib. Скачайте их по ссылкам из lib\README.txt
goto end

:fail
echo Ошибка компиляции.

:end
