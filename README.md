# 🚀 Rate Limiter Service

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-green?style=for-the-badge&logo=spring-boot)
![Redis](https://img.shields.io/badge/Redis-7.x-red?style=for-the-badge&logo=redis)

A high-performance, distributed Rate Limiter service built with Spring Boot and Redis. This project provides a robust solution for controlling traffic to your APIs using Aspect-Oriented Programming (AOP) and various rate-limiting algorithms.

## ✨ Features

-   **AOP Integration**: Seamlessly apply rate limits to any API endpoint using the `@RateLimit` annotation.
-   **Distributed State**: Uses Redis to maintain rate limit counters across multiple instances.
-   **Multiple Algorithms**: Designed to support various strategies:
    -   🌊 **Leaky Bucket** (Default)
    -   🪟 **Fixed Window**
    -   📉 **Sliding Window**
    -   🪙 **Token Bucket**
-   **Client Identification**: Rate limits based on `Client_id` for granular control.

## 🛠️ Tech Stack

-   [Redis](https://redis.io/download) (running on default port `6379`)
-   [Maven](https://maven.apache.org/download.cgi)

### Installation

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/aswinkhumar/rateLimiter.git
    cd rateLimiter
    ```

2.  **Configure Redis:**
    Ensure your Redis instance is running. The application defaults to `localhost:6379`. You can modify `src/main/resources/application.properties` if needed:
    ```properties
    spring.redis.host=localhost
    spring.redis.port=6379
    ```
    
    **Run Redis locally with Docker:**
    ```bash
    docker run --name redis -p 6379:6379 redis
    ```

3.  **Build the project:**
    ```bash
    mvn clean install
    ```

4.  **Run the application:**
    ```bash
    mvn spring-boot:run
    ```
    The server will start on port `9090`.

## 📖 Usage

### Applying Rate Limits

To rate limit an endpoint, simply annotate the controller method with `@RateLimit`. The aspect expects a `Client_id` query parameter to identify the caller.

```java
@RestController
public class RateLimitResource {

    @RateLimit
    @GetMapping("/getData")
    public ResponseEntity<String> getData(@RequestParam("Client_id") @NonNull String clientId) {
        return ResponseEntity.status(HttpStatus.OK).body("Welcome to rateLimiter!");
    }
}
```

### API Endpoints

| Method | Endpoint | Description | Parameters |
| :--- | :--- | :--- | :--- |
| `GET` | `/getData` | Protected resource | `Client_id` (required) |

**Example Request:**

```bash
curl "http://localhost:9090/getData?Client_id=client123"
```

**Response (Success):**
```
Welcome to rateLimiter!
```

**Response (Rate Limit Exceeded):**
```json
{
    "error": "Rate limit exceeded"
}
```