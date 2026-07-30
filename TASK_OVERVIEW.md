# Tennis Court Reservation Task - Pregled

## Cilj zadatka
Implementirati Spring Boot REST aplikaciju za online rezervaciju teniskih terena sa:
- registracijom i prijavom korisnika
- JWT autentifikacijom i autorizacijom
- dve uloge: `PLAYER` i `MANAGER`
- upravljanjem terenima od strane managera
- kreiranjem rezervacija od strane igrača
- odobravanjem/odbijanjem rezervacija od strane managera
- poslovnim pravilima za dužinu termina i preklapanje

## Redosled rada
1. **Postaviti osnovni Spring Boot projekat**
   - `Application.java`
   - `pom.xml` sa Spring Boot zavisnostima
2. **Definisati entitete i repozitorijume**
   - `model/` klase: `User`, `Court`, `Reservation`, `Role`, `ReservationStatus`, `CourtType`
   - `repository/` interfejsi: `UserRepository`, `CourtRepository`, `ReservationRepository`
3. **Implementirati autentifikaciju i autorizaciju**
   - `security/UserDetailsServiceImpl.java` - učitava korisnika iz baze
   - `security/JwtUtil.java` - generiše i validira JWT tokene
   - `security/JwtAuthenticationFilter.java` - skenira `Authorization` header i postavlja korisnika u SecurityContext
   - `security/SecurityConfig.java` - definiše sigurnosna pravila i štiti rute
4. **Dodati REST kontrolere za auth i resource pristup**
   - `controller/AuthController.java` - registracija i login
   - `controller/CourtController.java` - listanje i CRUD za terene
   - `controller/ReservationController.java` - kreiranje rezervacija i manager akcije
5. **Implementirati poslovnu logiku rezervacija**
   - `service/ReservationService.java`
   - pravila:
     - trajanje rezervacije <= 2h
     - start < end
     - proverava se preklapanje sa već `APPROVED` terminima
     - prilikom `APPROVED`, preklapajući `PENDING` termini se odbijaju
6. **Dodati validaciju i centralizovano rukovanje greškama**
   - DTO validacija u `ReservationController.CreateRequest`
   - `exception/GlobalExceptionHandler.java`
7. **Testirati end-to-end tok**
   - `src/test/java/com/metropolitan/it355/ispit/IntegrationAuthTests.java`
   - pokriva:
     - login i dobijanje JWT tokena
     - `PLAYER` ne može da kreira teren
     - `MANAGER` može da kreira teren
     - `PLAYER` može da kreira rezervaciju
     - `MANAGER` može da odobri rezervaciju
8. **Ukloniti nepotrebne zavisnosti i kod**
   - zadržati samo ono što je zadato
   - nije potrebno `spring-boot-starter-data-rest`
   - nije potrebno neiskorišćeni kod u kontrolerima ili testovima

## Glavne klase i njihove uloge

### `Application.java`
Ulazna tačka aplikacije.

### `model/` klase
- `User` - korisnici sistema sa poljima `username`, `password`, `role`
- `Court` - teren sa brojem, tipom, osvetljenjem, opisom
- `Reservation` - zahtev za termin sa datumom, početkom, krajem, statusom
- `Role` - enum `PLAYER`, `MANAGER`
- `ReservationStatus` - enum `PENDING`, `APPROVED`, `REJECTED`
- `CourtType` - tip terena (npr. `SLJAKA`)

### `repository/` interfejsi
- `UserRepository` - nalaženje korisnika po korisničkom imenu
- `CourtRepository` - čuvanje i filtriranje terena
- `ReservationRepository` - proveravanje stanja rezervacija i statusa

### `security/` paket
- `UserDetailsServiceImpl` - prebacuje `User` entitet u Spring Security `UserDetails`
- `JwtUtil` - JWT kreiranje i verifikacija
- `JwtAuthenticationFilter` - autorizacija zahteva po JWT tokenu
- `SecurityConfig` - sigurnosna pravila i ograničavanje pristupa ruta

### `controller/` paket
- `AuthController` - javni endpointi `/api/auth/register` i `/api/auth/login`
- `CourtController` - javni `GET /api/courts`, manager CRUD za terene
- `ReservationController` - igrači kreiraju rezervacije, manageri listaju i menjaju status

### `service/ReservationService.java`
Središnji sloj poslovne logike rezervacija.
- proverava validnost termina
- proverava da li je teren zauzet
- menja status rezervacije i odbija preklapajuće zahteve

### `exception/GlobalExceptionHandler.java`
Centralno rukovanje validacionim i poslovnim greškama.
- `400` za neispravne zahteve
- čisti JSON odgovor sa porukama greške

## Korak po korak kako radi zadatak
1. Korisnik se registruje preko `/api/auth/register`.
2. Korisnik se prijavljuje preko `/api/auth/login` i dobija JWT token.
3. Token se šalje u `Authorization: Bearer <token>` headeru.
4. `JwtAuthenticationFilter` čita token, validira ga i postavlja autentifikovanog korisnika.
5. `SecurityConfig` štiti rute:
   - `/api/auth/**` i Swagger rute su javne
   - sve ostale rute zahtevaju autentifikaciju
6. `CourtController`:
   - svi mogu da vide terene
   - samo `MANAGER` može da dodaje/menja/brise terene
7. `ReservationController`:
   - `PLAYER` kreira novi zahtev za rezervaciju
   - `MANAGER` vidi listu rezervacija i menja status
8. `ReservationService` proverava logiku:
   - minimalno i maksimalno trajanje
   - da li je teren već rezervisan
   - status `PENDING` prelazi u `APPROVED` ili `REJECTED`

## Važne napomene za ispit
- Redosled implementacije je bitan: prvo modeli, pa sigurnost, pa kontroleri, pa servis.
- JWT autentifikacija je ključna za zaštitu ruta.
- `MANAGER` i `PLAYER` imaju različite odgovornosti.
- Testovi pokrivaju ceo osnovni tok: auth + CRUD + rezervacije.
- Projekt treba biti minimalan: ne ubacuj funkcionalnosti koje nisu tražene.

## Korisni endpointi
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

## Šta treba da znaš za ispit
- `ReservationService` je mesto gde se nalazi stvarna logika rezervacije.
- `SecurityConfig` postavlja JWT filter i štiti rute.
- `AuthController` je sve što treba za login/registraciju.
- `ReservationController` koristi `@PreAuthorize` za manager operacije.
- `GlobalExceptionHandler` je tu da vraća jasne greške.
