ЛАБОРАТОРНАЯ РАБОТА №6, ВАРИАНТ 12
Вывод фрагментов текста шрифтами различного размера.
Размер шрифта и количество строк задаются на стороне клиента.

СТРУКТУРА ПРОЕКТА
  src/main/java/lab6/FontTextServlet.java  - сервлет-контроллер (проверка параметров, forward на JSP)
  src/main/java/lab6/TextService.java      - бизнес-логика (чтение файла, формирование фрагментов)
  src/main/java/lab6/TextFragment.java     - модель: строка текста + размер шрифта
  src/main/webapp/index.jsp                - форма ввода
  src/main/webapp/result.jsp               - вывод результата
  src/main/webapp/WEB-INF/web.xml          - дескриптор развёртывания
  src/main/webapp/WEB-INF/text/sample.txt  - текстовый файл на сервере
  build.bat / build.sh                     - скрипты сборки WAR-файла

ЧТО НУЖНО
  1. JDK (команды java и javac должны работать: javac -version).
     Нужен именно JDK, а не только JRE.
  2. Apache Tomcat 9.x (zip-архив, Core). Распакуйте в любую папку без кириллицы.
     Версию 9 берём потому, что в ней используются пакеты javax.servlet.*, как в методичке.

СБОРКА
  Windows:  build.bat "C:\tomcat\apache-tomcat-9.0.xxx"
  Linux/Mac: ./build.sh /opt/apache-tomcat-9.0.xxx
  Результат: build/FontTextApp.war

ЗАПУСК
  1. Скопируйте build/FontTextApp.war в папку  <tomcat>/webapps
  2. Задайте переменную JAVA_HOME (путь к JDK), если Tomcat не запускается.
  3. Запустите  <tomcat>/bin/startup.bat  (Linux/Mac: startup.sh)
  4. Откройте в браузере  http://localhost:8080/FontTextApp/
  5. Остановка: <tomcat>/bin/shutdown.bat

  Если порт 8080 занят, измените его в <tomcat>/conf/server.xml
  (атрибут port у <Connector ... protocol="HTTP/1.1">), например на 8087.

КАК ПОЛЬЗОВАТЬСЯ
  Введите размер шрифта первой строки (8-72 px), количество строк (1-50)
  и шаг увеличения шрифта (0-10 px). Нажмите "Показать".
  Первая строка выводится заданным размером, каждая следующая крупнее на значение шага.
  Шаг 0 - все строки одного размера.
  Чтобы поменять выводимый текст, отредактируйте WEB-INF/text/sample.txt и пересоберите проект.
