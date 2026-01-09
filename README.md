# URL Shortener API

A simple and efficient URL Shortener service built with Spring Boot.

## Features

- **Shorten URL**: Convert a long URL into a 6-character short code.
- **Validity**: Set an expiration date for the short link.
- **Uniqueness**: Guarantees unique short codes.
- **Persistence**: Uses H2 database (file-based) for data persistence.
- **Validation**:
    - Validates URL format.
    - Prevents duplicate storage of the same active URL.
    - Handles expired URLs gracefully.

## Tech Stack

- Java 25
- Spring Boot 4.0.1
- Spring Data JPA
- H2 Database (File-based)
- Lombok

## API Documentation

### 1. Shorten URL

**Endpoint:** `POST /api/shorten`

**Description:** Accepts a long URL and an expiration timestamp, returns a shortened URL.

**Request Body:**

```json
{
  "originalUrl": "https://example.com/some/very/long/url",
  "validity": "2026-01-15T23:59:59"
}
```

- `originalUrl` (required): The valid URL to shorten.
- `validity` (required): The ISO-8601 timestamp when the link should expire.

**Success Response (200 OK):**

```json
{
  "shortUrl": "http://localhost:8080/r/Ab12Cd",
  "originalUrl": "https://example.com/some/very/long/url",
  "expiresAt": "2026-01-15T23:59:59"
}
```

**Error Response (400 Bad Request):**

```json
{
  "originalUrl": "Invalid URL format"
}
```

### 2. Get Original URL

**Endpoint:** `GET /r/{shortCode}`

**Description:** Redirects or returns the original URL for a given short code. (Note: Current implementation returns JSON as per assignment requirements, instead of specific 302 redirect, though easy to adapt).

**Response (200 OK):**

```json
{
  "originalUrl": "https://example.com/some/very/long/url",
  "expiresAt": "2026-01-15T23:59:59"
}
```

**Error Response (410 Gone):**

```json
{
  "error": "url expired"
}
```

**Error Response (404 Not Found):**

```json
{
  "error": "URL not found"
}
```

## Database Schema

**Table: `url_mappings`**

| Column | Type | Constraints | Description |
|:---|:---|:---|:---|
| `id` | BIGINT | PK, Auto Inc | Primary Key |
| `original_url` | VARCHAR(2048) | Not Null | The original long URL |
| `short_code` | VARCHAR(10) | Unique, Not Null | The generated short code |
| `expires_at` | TIMESTAMP | Not Null | Expiration timestamp |
| `created_at` | TIMESTAMP | | Record creation timestamp |

## Running the Application

1. Ensure Java 25 is installed.
2. Run the application:
   ```bash
   ./gradlew bootRun
   ```
3. The server will start at `http://localhost:8080`.
4. H2 Console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/shortenerMain`, User: `sa`, Password: `password`).
