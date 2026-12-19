# Songify – klient REST (przykładowe rozwiązanie zadania 02.01, Spring Ready)

Zadanie: zintegruj klienta REST z nowym API Songify (`/songs`) zamiast przykładowego serwera
(`/shawn/songs`) i pamiętaj, że zmieniły się ciała zapytań i odpowiedzi.

Ten projekt to **klient**, nie serwer. Wołamy API Songify na dwa sposoby:

| Klient | Gdzie | Jak |
|---|---|---|
| RestTemplate | `resttemplate/RestTemplateSongifyClient` | ręcznie budujemy wywołania (`getForObject`, `exchange`, `patchForObject`) |
| Feign | `feign/SongifyFeignApi` | opisujemy interfejs adnotacjami, implementację generuje Spring Cloud OpenFeign |

Oba implementują wspólny interfejs `SongifyClient`, więc scenariusz demo (`demo/DemoRunner`)
jest napisany raz.

## Endpointy Songify, które obsługuje klient

| Metoda | Ścieżka | Ciało zapytania | Odpowiedź |
|---|---|---|---|
| GET | `/songs?limit=` | – | `{"songs": {"1": {"name", "artist"}, ...}}` |
| GET | `/songs/{id}` | – | `{"song": {"name", "artist"}}` |
| POST | `/songs` | `{"songName", "artist"}` | `{"song": {"name", "artist"}}` |
| PUT | `/songs/{id}` | `{"songName", "artist"}` | `{"song": "nazwa", "artist": "..."}` (płaska!) |
| PATCH | `/songs/{id}` | `{"songName"?, "artist"?}` | `{"updatedSong": {"name", "artist"}}` |
| DELETE | `/songs/{id}` | – | `{"message", "status"}` |

Zwróć uwagę na różnice: w żądaniu pole nazywa się `songName`, a w odpowiedzi `name`;
odpowiedź PUT ma inny kształt niż pozostałe.

## Pułapki, które tu rozwiązano

1. **PATCH** – domyślny `HttpURLConnection` rzuca `Invalid HTTP method: PATCH`.
   RestTemplate używa klienta opartego o `java.net.http.HttpClient` (`RestTemplateConfig`),
   a Feign dostaje Apache HttpClient 5 przez zależność `feign-hc5`.
2. **PATCH z nullami** – `PartiallyUpdateSongRequest` ma `@JsonInclude(NON_NULL)`,
   żeby nie nadpisać pól, których nie chcemy zmieniać.
3. **DELETE z ciałem odpowiedzi** – serwer zwraca JSON, więc w RestTemplate używamy `exchange`,
   a nie `delete()`.
4. **Błędy HTTP** – RestTemplate rzuca `HttpClientErrorException`, Feign `FeignException`.

## Jak uruchomić

1. Uruchom serwer Songify na `http://localhost:8080` (adres zmienisz w
   `songify.server.url` w `application.properties`).
2. Uruchom klienta (Java 17+):

```bash
./mvnw spring-boot:run
```

(lub `mvn spring-boot:run`). Po starcie klient przejdzie po wszystkich endpointach, najpierw
przez RestTemplate, potem przez Feign, i wypisze wyniki w logach.

Testy (bez serwera): `mvn test`.

## Struktura

```
src/main/java/pl/javaready/songifyclient
├── SongifyClient.java              # wspólny kontrakt
├── SongifyClientApplication.java
├── config/RestTemplateConfig.java
├── dto/request, dto/response       # rekordy z ciałami zapytań i odpowiedzi
├── resttemplate/                   # klient RestTemplate
├── feign/                          # klient Feign (+ adapter do SongifyClient)
└── demo/DemoRunner.java            # scenariusz demo
```
