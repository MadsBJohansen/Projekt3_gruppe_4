# Bilabonnement.dk

Projekt 3, 2. semester, F26A, gruppe 4.

## Forudsætninger

- IntelliJ IDEA
- Java 25
- MySQL Server på `localhost:3306`
- MySQL Workbench
- MySQL-brugeren `F26A` skal være oprettet med de rettigheder, der fremgår af opgavebeskrivelsen.

## 1. Hent projektet

Klon [projektet fra GitHub](https://github.com/MadsBJohansen/Projekt3_gruppe_4), og åbn projektmappen i IntelliJ.
Vælg Java 25, og indlæs Maven-afhængighederne.

## 2. Opret databasen

Opret forbindelse til MySQL Server i MySQL Workbench.

- Brugernavn: `F26A`
- Adgangskode: `1234`

SQL-scriptene ligger i `src/main/resources/templates/SQLQueries/`.

**Vigtigt:** `createDB.sql` sletter en eventuel eksisterende database med navnet `projekt3_gruppe_4_db` og alle dens data. Kontrollér forbindelsen, før du kører scriptet.

Åbn og kør begge scripts i denne rækkefølge i MySQL Workbench.

1. `createDB.sql` opretter databasen og tabellerne.
2. `initData.sql` indsætter testdata og demobrugeren.

## 3. Start applikationen

Kør `Projekt3Gruppe4Application.java` i IntelliJ.

Åbn [http://localhost:8080](http://localhost:8080) i browseren.

## 4. Log ind i applikationen

- Brugernavn: `demo`
- Adgangskode: `demo`
