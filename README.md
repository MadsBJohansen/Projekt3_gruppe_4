# Bilabonnement.dk

Projekt 3, 2. semester, F26A, gruppe 4.

## Forudsætninger

- IntelliJ IDEA
- Java 25
- MySQL Server på `localhost:3306`
- MySQL Workbench
- MySQL-brugeren `F26A` med adgangskoden `1234` (kan oprettes med createUser.sql, se trin 2)

## 1. Hent projektet

Klon [projektet fra GitHub](https://github.com/MadsBJohansen/Projekt3_gruppe_4), og åbn projektmappen i IntelliJ.
Vælg Java 25, og indlæs Maven-afhængighederne.

## 2. Opret databasen
SQL-scriptene ligger i `src/main/resources/templates/SQLQueries/`.

**Kun hvis F26A mangler eller ikke har rettigheder:**
Log ind i MySQL Workbench som `root` (eller en anden administrator), og kør `createUser.sql`. Scriptet opretter F26A, hvis brugeren ikke findes, og giver adgang til `projekt3_gruppe_4_db`.

Opret derefter forbindelse til MySQL Server som:

- Brugernavn: `F26A`
- Adgangskode: `1234`


**Vigtigt:** `createDB.sql` sletter en eventuel eksisterende database med navnet `projekt3_gruppe_4_db` og alle dens data. Kontrollér forbindelsen, før du kører scriptet.

Kør begge scripts i denne rækkefølge i MySQL Workbench.

1. `createDB.sql` opretter databasen og tabellerne.
2. `initData.sql` indsætter testdata og demobrugeren.

## 3. Start applikationen

Kør `Projekt3Gruppe4Application.java` i IntelliJ.

Åbn [http://localhost:8080](http://localhost:8080) i browseren.

## 4. Log ind i applikationen

- Brugernavn: `demo`
- Adgangskode: `demo`

Derudover eksisterer der testbrugere til hver rolle (adgangskode `demo` for alle):

- `al`: Dataregistrering
- `rasmus`: Skade og udbedring
- `gustav`: Forretningsudvikler
- `mads`: Admin (adgang til alt)

## 5. Ansvarlige i koden

Kommentarerne i koden viser de ansvarlige med initialer:

| Navn | Initialer |
|---|---|
| Aleni Agami | AA |
| Gustav Clement | GC |
| Mads Johansen | MJ |
| Rasmus Gøtze | RG |
