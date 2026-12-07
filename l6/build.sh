#!/bin/sh
# Сборка проекта. Использование:  ./build.sh /путь/к/tomcat9
TOMCAT="${1:-$TOMCAT_HOME}"
if [ -z "$TOMCAT" ] || [ ! -f "$TOMCAT/lib/servlet-api.jar" ]; then
    echo "Укажите папку Tomcat: ./build.sh /путь/к/apache-tomcat-9.x.x"
    exit 1
fi
set -e
rm -rf build
mkdir -p build/FontTextApp/WEB-INF/classes
cp -r src/main/webapp/. build/FontTextApp/
javac -encoding UTF-8 --release 11 -cp "$TOMCAT/lib/servlet-api.jar" \
      -d build/FontTextApp/WEB-INF/classes src/main/java/lab6/*.java
(cd build/FontTextApp && jar -cf ../FontTextApp.war .)
echo "Готово: build/FontTextApp.war"
echo "Скопируйте его в $TOMCAT/webapps и запустите Tomcat."
