# Tennis Court Reservation System

Ovaj projekat implementira REST aplikaciju za rezervaciju teniskih terena korišćenjem Spring Boot-a.
Cilj je obezbediti autentifikaciju, autorizaciju, upravljanje terenima i rezervacijama prema zadatim pravilima.

## Zadatak

Razviti platformu koja omogućava igračima i upravnicima teniskog kluba da se registruju, prijave i koriste sistem za online rezervaciju teniskih terena koristeći Spring Boot i REST pristup.

- Implementirati REST endpoint za registraciju i prijavu korisnika
- Omogućiti autentifikaciju i autorizaciju koristeći Spring Security
- Koristiti heširanje lozinki i zaštitu ruta putem JWT tokena
- Postaviti dve vrste korisnika/uloga: `PLAYER` (igrač) i `MANAGER` (upravnik kluba)
- Igrači mogu pregledati dostupne terene po podlozi i osvetljenju
- Igrači mogu slati zahteve za rezervaciju odabranog termina
- Upravnici mogu upravljati inventarom terena (dodavanje novih, izmena, brisanje)
- Upravnici mogu odobravati ili odbijati rezervacije
- Sistem mora sprovesti striktna poslovna pravila za sprečavanje preklapanja termina i ograničenje maksimalnog vremena igranja

- Poslovna pravila:
  - rezervacije traju najviše 2 sata
  - početak mora biti pre kraja termina
  - ne sme postojati preklapanje sa već odobrenim rezervacijama
  - prilikom odobravanja rezervacije, preklapajući zahtevi koji su u statusu `PENDING` se automatski odbijaju

## Kako je radjeno

1. Postavljen je osnovni Spring Boot projekat sa `pom.xml` koji sadrži:
   - Spring Boot Starter Web
   - Spring Boot Starter Security
   - Spring Boot Starter Data JPA
   - H2 baza
   - JWT biblioteka (`jjwt`)
   - OpenAPI UI za dokumentaciju

2. Definisani su entiteti i repozitorijumi:
   - `User`, `Court`, `Reservation`, `Role`, `ReservationStatus`, `CourtType`
   - `UserRepository`, `CourtRepository`, `ReservationRepository`

3. Implementirana je sigurnost:
   - `JwtUtil` generiše i validira JWT tokene
   - `JwtAuthenticationFilter` čita `Authorization` header i postavlja autentifikovanog korisnika u `SecurityContext`
   - `SecurityConfig` definiše sigurnosna pravila i omogućava javne `auth` rute, dok sve ostale rute zahtevaju autentifikaciju

4. Dodati su kontroleri za REST API:
   - `AuthController` sa `/api/auth/register` i `/api/auth/login`
   - `CourtController` sa javnim GET rutama i manager CRUD rutama
   - `ReservationController` sa kreiranjem rezervacija za igrače i menjanjem statusa za menadžere

5. Uvedena je poslovna logika za rezervacije u `ReservationService`:
   - proverava se maksimalno trajanje rezervacije
   - proverava se početak i kraj termina
   - sprečava se preklapanje sa već odobrenim terminima
   - menja se status rezervacije i automatski se odbijaju preklapajući `PENDING` zahtevi

6. Dodat je globalni `GlobalExceptionHandler` za formatirane greške i validaciju zahteva.

7. Testiran je ključni tok kroz integracione testove u `IntegrationAuthTests.java`:
   - login i dobijanje JWT tokena
   - manager ne može da pristupi utakmičarskim rutama bez odgovarajuće uloge
   - manager može da kreira teren
   - player može da kreira rezervaciju
   - manager može da odobri rezervaciju

## Pokretanje

1. Pokreni Maven testove:

```bash
./mvnw test
```

2. Pokreni aplikaciju lokalno:

```bash
./mvnw spring-boot:run
```

3. API će biti dostupan na:

```
http://localhost:8080
```

4. Swagger/OpenAPI dokumentacija:

```
http://localhost:8080/swagger-ui.html
```

## Bitne rute

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/courts`
- `GET /api/courts/{id}`
- `POST /api/courts` (manager)
- `PUT /api/courts/{id}` (manager)
- `DELETE /api/courts/{id}` (manager)
- `POST /api/reservations` (player)
- `GET /api/reservations` (manager)
- `PUT /api/reservations/{id}/status` (manager)

## Dodatna dokumentacija

- `TASK_OVERVIEW.md` - pregled zadatka i koraci rada
- `API_CHEATSHEET.md` - uputstvo za korišćenje API-ja

## Napomena

Projekat koristi H2 in-memory bazu, što znači da se podaci ne čuvaju trajno između pokretanja aplikacije.

## GitHub

Repozitorijum je postavljen na:

https://github.com/zivkovicn47/IT355-Ispitni-Zadatak-Jun-2026.git
