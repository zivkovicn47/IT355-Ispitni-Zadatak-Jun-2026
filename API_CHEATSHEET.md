# API Cheat Sheet

## Osnovna pravila
- `POST /api/auth/register` i `POST /api/auth/login` su javni endpointi.
- Svaki drugi endpoint zahteva `Authorization: Bearer <token>`.
- `PLAYER` može:
  - pregledati terene
  - kreirati rezervaciju
- `MANAGER` može:
  - dodavati, menjati i brisati terene
  - pregledati rezervacije
  - menjati status rezervacije

---

## 1. Registracija korisnika
**POST** `/api/auth/register`

Body (JSON):
```json
{
  "username": "player1",
  "password": "secret",
  "role": "PLAYER"
}
```

Odgovor:
```json
{
  "username": "player1"
}
```

Napomena: `role` je opcionalno, podrazumevano je `PLAYER`.

---

## 2. Prijava korisnika
**POST** `/api/auth/login`

Body (JSON):
```json
{
  "username": "player1",
  "password": "secret"
}
```

Odgovor:
```json
{
  "token": "<jwt-token>"
}
```

Napomena: token se koristi u `Authorization` headeru za zaštićene zahteve.

---

## 3. Pregled liste terena
**GET** `/api/courts`

Primeri upita:
- Svi tereni: `/api/courts`
- Filter po tipu: `/api/courts?type=SLJAKA`
- Filter po osvetljenju: `/api/courts?hasLights=true`

Odgovor je lista terena.

---

## 4. Pregled detalja terena
**GET** `/api/courts/{id}`

Primer:
- `/api/courts/1`

Odgovor:
```json
{
  "id": 1,
  "number": "C1",
  "courtType": "SLJAKA",
  "hasLights": true,
  "description": "Teret za trening"
}
```

---

## 5. Dodavanje novog terena (manager)
**POST** `/api/courts`

Header:
```
Authorization: Bearer <token>
```

Body:
```json
{
  "number": "C3",
  "courtType": "BETON",
  "hasLights": false,
  "description": "Novi teren"
}
```

Odgovor: vraća kreirani objekat terena.

---

## 6. Izmena terena (manager)
**PUT** `/api/courts/{id}`

Header:
```
Authorization: Bearer <token>
```

Body:
```json
{
  "number": "C3",
  "courtType": "TRAVA",
  "hasLights": true,
  "description": "Ažuriran teren"
}
```

Odgovor: vraća ažurirani objekat terena.

---

## 7. Brisanje terena (manager)
**DELETE** `/api/courts/{id}`

Header:
```
Authorization: Bearer <token>
```

Odgovor: status 200 ili 404 ako teren ne postoji.

---

## 8. Kreiranje rezervacije (player)
**POST** `/api/reservations`

Header:
```
Authorization: Bearer <token>
```

Body:
```json
{
  "courtId": 1,
  "date": "2026-08-01",
  "start": "10:00",
  "end": "11:30"
}
```

Odgovor: vraća objekat rezervacije sa statusom `PENDING`.

Napomena:
- trajanje ne sme biti duže od 2 sata
- termin ne sme preklapati postojeću `APPROVED` rezervaciju

---

## 9. Pregled svih rezervacija (manager)
**GET** `/api/reservations`

Header:
```
Authorization: Bearer <token>
```

Opcionalni filter:
- `/api/reservations?status=PENDING`
- `/api/reservations?status=APPROVED`
- `/api/reservations?status=REJECTED`

Odgovor: lista rezervacija.

---

## 10. Promena statusa rezervacije (manager)
**PUT** `/api/reservations/{id}/status?status=APPROVED`

Header:
```
Authorization: Bearer <token>
```

Primeri:
- `/api/reservations/1/status?status=APPROVED`
- `/api/reservations/1/status?status=REJECTED`

Odgovor: vraća ažuriranu rezervaciju.

Napomena:
- kada manager odobri rezervaciju, svi preklapajući `PENDING` zahtevi za isti teren i datum se automatski odbijaju.

---

## Primer toka
1. Registruj se kao manager:
```json
{
  "username": "manager",
  "password": "pass",
  "role": "MANAGER"
}
```
2. Prijavi se i sačuvaj token.
3. Kreiraj teren.
4. Registruj se kao igrač i prijavi se.
5. Kreiraj rezervaciju za teren.
6. Prijavi se kao manager i odobri rezervaciju.

---

## Važni zaglavlja
- `Content-Type: application/json`
- `Authorization: Bearer <token>`

---

## Napomena
Ako koristiš Swagger UI, endpointi su dostupni na `/swagger-ui.html` i `/v3/api-docs`.
