# Caching Proxy Server

A CLI-based caching proxy server built with Java and Spring Boot. It forwards HTTP requests to an origin server, caches the responses in memory, and returns cached responses for repeated requests — reducing load on the origin server and improving response time.
https://roadmap.sh/projects/caching-server
## How It Works

```
First Request (MISS):
Client → Proxy → Origin Server → Proxy stores response → Client
                                        ↓
Second Request (HIT):                HashMap cache
Client → Proxy → returns cached response → Client
```

On every response, the proxy adds an `X-Cache` header:
- `X-Cache: MISS` — response was fetched from the origin server
- `X-Cache: HIT` — response was returned from the local cache

---

## Requirements

- Java 21+
- Maven 3.x

---

## Build

```shell
mvn clean package -DskipTests
```

---

## Usage

### Start the proxy server

```shell
java -jar target/CachingProxy-0.0.1-SNAPSHOT.jar --port <number> --origin <url>
```

**Example:**

```shell
java -jar target/CachingProxy-0.0.1-SNAPSHOT.jar --port 3000 --origin https://dummyjson.com
```

This starts the proxy on port `3000`. All requests to `http://localhost:3000` are forwarded to `https://dummyjson.com`.

---

### Make a request

```shell
curl -v http://localhost:3000/products
```

First call returns `X-Cache: MISS` — fetched from origin.
Second call returns `X-Cache: HIT` — served from cache.

---

### Clear the cache

```shell
java -jar target/CachingProxy-0.0.1-SNAPSHOT.jar --port 3000 --clear-cache
```

---

## Project Structure

```
src/main/java/com/proxy/
│
├── CachingProxyApplication.java   # Entry point — parses CLI args, starts server
├── ProxyController.java           # Handles requests — HIT/MISS logic, forwards to origin
└── CacheService.java              # In-memory HashMap cache — get, put, clear
```

---

## Architecture Decisions

- **`HashMap<String, String>`** — used as the in-memory cache. Key is `METHOD:path` (e.g. `GET:/products`), value is the response body.
- **`RestTemplate`** — used as the HTTP client to forward requests to the origin server.
- **`@Service`** — `CacheService` is a Spring-managed singleton, so the same cache instance is shared across all requests.
- **`System.setProperty`** — CLI arguments are passed into the Spring context via system properties, allowing `@Value` injection in controllers.
- **`--clear-cache`** sends an HTTP DELETE to the running server's `/cache` endpoint, enabling cache clearing without restarting the server.

---

## Example Test Flow

```shell
# 1. Start server
java -jar target/CachingProxy-0.0.1-SNAPSHOT.jar --port 3000 --origin https://dummyjson.com

# 2. First request - MISS
curl -v http://localhost:3000/products

# 3. Second request - HIT (instant, no origin call)
curl -v http://localhost:3000/products

# 4. Clear cache
java -jar target/CachingProxy-0.0.1-SNAPSHOT.jar --port 3000 --clear-cache

# 5. Next request - MISS again
curl -v http://localhost:3000/products
```

---

## Built With

- [Java 21](https://openjdk.org/)
- [Spring Boot 3.x](https://spring.io/projects/spring-boot)
- [Maven](https://maven.apache.org/)

---

## Reference

Project idea from [roadmap.sh](https://roadmap.sh/projects/caching-server)
