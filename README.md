
# Music Festival Manager

Java Swing приложение за каталог на музикални фестивали.
Данните се съхраняват в SQL Server чрез JDBC.

## Функции

- Показване на музикалните фестивали.
- Добавяне на нов фестивал.
- Изтриване на избран фестивал.
- Обновяване на таблицата.
- Сортиране по колони.
- Help > About - информация за студента и темата.

## Необходими програми

- JDK 17 или по-нов
- Visual Studio Code
- SQL Server Express
- SQL Server Management Studio
- Microsoft JDBC Driver 13.6.3

## Стартиране

1. Изпълнете файла festivalmanager.sql в SSMS.
2. Активирайте TCP/IP и задайте порт 1433.
3. Разрешете SQL Server Authentication.
4. Създайте потребител festival_user с достъп до базата festivalmanager и права db_datareader и db_datawriter. 
5. Изтеглете [Microsoft JDBC Driver 13.6.3](https://learn.microsoft.com/en-us/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server) и поставете файла mssql-jdbc-13.6.3.jre11.jar в папката lib.

6. Отворете папката на проекта във Visual Studio Code.
7. Отворете терминал в папката на проекта и изпълнете:

```powershell
java -cp "lib/mssql-jdbc-13.6.3.jre11.jar" "src/MusicFestivalManager.java"
```

Командата изисква терминалът да използва JDK 17 или по-нов. При необходимост посочете пълния път до java.exe.

При стартиране въведете паролата на SQL потребителя. Паролата не се съхранява в програмния код.

## База данни

Таблицата festivals съдържа ID, име на фестивала, държава, примерна цена на билет в евро и брой дни.

Въведените данни са примерни.

## Тестване

Приложението е тествано успешно с Java 27 и SQL Server 2025 Express. Проверени са показването, добавянето, изтриването, сортирането и обновяването на записите.
