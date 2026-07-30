# Tennis Court Reservation System

Ovaj projekat implementira REST aplikaciju za rezervaciju teniskih terena korišćenjem Spring Boot-a.
Cilj je obezbediti autentifikaciju, autorizaciju, upravljanje terenima i rezervacijama prema zadatim pravilima.

## Zadatak

Razviti platformu koja omogućava igračima i upravnicima teniskog kluba da se registruju, prijave i koriste sistem za online rezervaciju teniskih terena koristeći Spring Boot okvir i REST pristup. Igrači mogu pregledati dostupne terene na osnovu podloge i osvetljenja, te slati zahteve za rezervaciju određenog termina. Upravnici kluba upravljaju inventarom terena (dodavanje novih, izmena specifikacija) i odobravaju ili odbijaju rezervacije. Sistem mora sprovesti striktna poslovna pravila kako bi se sprečilo preklapanje termina i ograničilo maksimalno vreme igranja.

### Funkcionalni zahtevi

1. Registracija i prijava korisnika (5 poena)
   - Implementirati REST endpoint za registraciju i prijavu novih korisnika. (1 poen)
   - Omogućiti autentifikaciju i autorizaciju koristeći Spring Security (heširanje lozinki, zaštita ruta putem JWT-a ili sesije). (3 poena)
   - Postaviti dve vrste korisnika/uloga: player (igrač) i manager (upravnik kluba). (1 poen)

2. Platforma za igrače (6 poena)
   - Implementirati REST endpoint za dobijanje liste svih teniskih terena sa osnovnim podacima (broj terena, vrsta podloge: šljaka/beton/trava, prisustvo reflektora za noćno osvetljenje). (1.5 poena)
   - Implementirati REST endpoint za pregled detalja i zauzetosti određenog terena po njegovom ID-u. (1.5 poena)
   - Dodati mogućnost slanja zahteva za rezervaciju terena (sadrži ID terena, datum, vreme početka i vreme kraja). (1 poen)
   - Poslovna pravila rezervacije: Po kreiranju, rezervacija dobija status PENDING. Trajanje pojedinačne rezervacije ne sme preći maksimalno 2 sata. Sistem ne sme dozvoliti kreiranje zahteva ukoliko se termin preklapa sa već odobrenom rezervacijom (APPROVED) za taj isti teren. (2 poena)

3. Platforma za upravnike kluba (6 poena)
   - Implementirati REST endpoint-e za dodavanje novog terena, izmenu podataka o terenu (podloga, osvetljenje, opis) i brisanje terena po ID-u. (2 poena)
   - Implementirati REST endpoint za pregled svih pristiglih rezervacija igrača, uz mogućnost filtriranja po statusu (PENDING, APPROVED, REJECTED). (2 poena)
   - Implementirati REST endpoint za promene statusa rezervacije (odobravanje ili odbijanje). Kada upravnik odobri zahtev (APPROVED), taj termin se zvanično blokira; svi ostali preklapajući PENDING zahtevi za taj teren i taj termin moraju automatski biti odbijeni (REJECTED). (2 poena)

### Tehnički zahtevi

1. Testiranje (2 poena)
   - Test 1: Potvrditi da zahtev za rezervaciju prolazi ako je teren slobodan i trajanje kraće od 2 sata, a vraća grešku (400 Bad Request / 409 Conflict) ako korisnik pokušava da zapiše teren na npr. 3 sata ili u zauzetom slotu. (1 poen)
   - Test 2: Nakon što upravnik odobri rezervaciju, sledeći pokušaj rezervacije koji se vremenski seče sa odobrenim terminom mora biti odbijen. (1 poen)

2. Dokumentacija za Postman (1 poen)
   - Dokumentovati sve REST endpoint-e aplikacije koristeći Swagger/OpenAPI specifikaciju (registracija/prijava, upravljanje terenima, slanje i obrada rezervacija sa pripadajućim validacijama). (1 poen)

Projekti koji nisu funkcionalni (ne mogu se pokrenuti usled grešaka u kodu) se ne ocenjuju.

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
