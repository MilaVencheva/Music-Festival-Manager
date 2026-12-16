IF DB_ID(N'festivalmanager') IS NULL
    CREATE DATABASE festivalmanager;
GO
USE festivalmanager;
GO

IF OBJECT_ID(N'dbo.festivals', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.festivals (
        id INT NOT NULL PRIMARY KEY,
        festival VARCHAR(50) COLLATE Cyrillic_General_CI_AS NOT NULL,
        country VARCHAR(50) COLLATE Cyrillic_General_CI_AS NOT NULL,
        price FLOAT NOT NULL,
        days INT NOT NULL
    );

    -- Sample data for testing, not actual ticket offers.
    INSERT INTO dbo.festivals (id, festival, country, price, days) VALUES
        (1, 'Beach, Please!', 'Romania', 120, 5),
        (2, 'Tomorrowland', 'Belgium', 300, 3),
        (3, 'Sziget', 'Hungary', 200, 6),
        (4, 'Untold', 'Romania', 180, 4),
        (5, 'EXIT', 'Serbia', 100, 4);
END;
GO
SELECT id, festival, country, price, days FROM dbo.festivals ORDER BY id;
GO
