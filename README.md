# Spring Boot Fast Track

Aplikacja „payments” (karty płatnicze i transakcje) rozwijana krok po kroku. Każdy branch to jedna lekcja zbudowana na poprzedniej, więc zakres lekcji pokazuje `git diff`, np.:

```bash
git diff 04-Spring-Data..05-Spring-Web-MVC --stat
```

| Branch | Temat |
|---|---|
| `01-Application` | Czysta Java: domena, porty i use case'y, ręczne DI (composition root), ręczne proxy |
| `02-Spring-Boot-DI-annotation` | Spring Boot: component scan, stereotypy, kwalifikatory, `@Value`, zasięgi, cykl życia |
| `02-Spring-Boot-DI-java-config` | `@Configuration` / `@Bean`, nazwy i aliasy beanów, profile |
| `03-Spring-Boot-AOP` | Aspekty: logowanie, pomiar czasu, retry, cache, walidacja parametrów, blokady |
| `04-Spring-Data` | Spring Data JPA i MongoDB, Flyway, transakcje, JdbcClient, zdarzenia transakcyjne |
| `05-Spring-Web-MVC` | REST, Problem Details, walidacja, wersjonowanie API, SSE, klient HTTP, OpenAPI, Actuator |
| `06-Spring-Security` | Spring Security: użytkownicy w bazie, form login, Basic, JWT, API key, method security |
| `07-Spring-OAuth2` | OAuth2 / OpenID Connect z Keycloak (resource server i logowanie OIDC) |
| `08-Spring-Security-LDAP` | Uwierzytelnianie LDAP (OpenLDAP), grupy jako role |
| `09-Tests` | Testowanie od domeny po integrację: JUnit, Mockito, ArchUnit, slice'y, Testcontainers |

`master` zawiera stan końcowy (branch `09-Tests`).

## Wymagania

- JDK 25
- Docker (PostgreSQL, MongoDB, OpenLDAP, Keycloak oraz Testcontainers)

## Uruchomienie

```bash
./mvnw test                     # testy jednostkowe i slice (bez Dockera)
./mvnw verify                   # dodatkowo testy integracyjne *IT (Testcontainers)
./mvnw spring-boot:test-run     # aplikacja z kontenerami uruchomionymi przez Testcontainers
docker compose up -d            # usługi z docker-compose.yml
./mvnw spring-boot:run          # aplikacja (H2 w pamięci)
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
./mvnw spring-boot:run -Dspring-boot.run.profiles=mongo
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Przykładowe żądania HTTP są w pliku `client.http`.
