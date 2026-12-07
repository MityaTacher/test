#!/bin/sh
# Сборка проекта. Использование:  ./build.sh /путь/к/tomcat9
TOMCAT="${1:-$TOMCAT_HOME}"
if [ -z "$TOMCAT" ] || [ ! -f "$TOMCAT/lib/servlet-api.jar" ]; then
    echo "Укажите папку Tomcat: ./build.sh /путь/к/apache-tomcat-9.x.x"
    exit 1
fi
for f in jstl-1.2.jar derby-10.17.1.0.jar derbyshared-10.17.1.0.jar; do
    if [ ! -f "lib/$f" ]; then
        echo "Нет файла lib/$f - скачайте его (см. lib/README.txt)"
        exit 1
    fi
done
set -e
rm -rf build
mkdir -p build/CurrencyApp/WEB-INF/classes build/CurrencyApp/WEB-INF/lib
cp -r src/main/webapp/. build/CurrencyApp/
cp -r src/main/resources/. build/CurrencyApp/WEB-INF/classes/
cp lib/*.jar build/CurrencyApp/WEB-INF/lib/
javac -encoding UTF-8 --release 11 -cp "$TOMCAT/lib/servlet-api.jar" \
      -sourcepath src/main/java -d build/CurrencyApp/WEB-INF/classes \
      src/main/java/lab7/web/AppContextListener.java \
      src/main/java/lab7/web/EncodingFilter.java \
      src/main/java/lab7/web/MainServlet.java
(cd build/CurrencyApp && jar -cf ../CurrencyApp.war .)
echo "Готово: build/CurrencyApp.war"
echo "Скопируйте его в $TOMCAT/webapps и запустите Tomcat."
