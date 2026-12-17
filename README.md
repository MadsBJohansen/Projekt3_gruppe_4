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

## 5. Se, hvem der har skrevet koden

Det kræver, at projektet er klonet med Git. En ZIP-fil fra GitHub har ikke historikken med.

**Linje for linje:**

1. Åbn en fil i IntelliJ.
2. Højreklik i margenen ved linjenumrene, og vælg **Annotate with Git Blame**.
3. Hver linje viser nu, hvem der sidst har ændret den og hvornår. Klik på en linje for at se dens commit.

**Over klasser og metoder:**

1. Åbn **Settings > Editor > Inlay Hints > Code vision** (macOS: **IntelliJ IDEA > Settings**).
2. Sæt flueben ved **Code author**, og klik **OK**.

**Alle commits:** Åbn Git-vinduet med `Alt+9` (macOS: `Cmd+9`), og vælg fanen **Log**.

Navne i Git-historikken:

| Navn | Initialer i koden | Vises i Git som |
|---|---|---|
| Aleni Agami | AA | `aL`, `alagami-ux` |
| Gustav Clement | GC | `Gustav Clement` |
| Mads Johansen | MJ | `Mads Johansen` |
| Rasmus Gøtze | RG | `rhgoetze`, `Rhgoetze` |
