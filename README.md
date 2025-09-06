# GitHub Repository Popularity Scorer

A Spring Boot 3 application that queries GitHub’s REST API, fetches repositories by language and creation date, and computes a custom **popularity score** based on stars, forks, and recency.  

The project follows GitHub REST API **best practices** (see below).

---

## Features
- ✅ Fetch repositories by language and date  
- ✅ Compute popularity score = `stars * 0.6 + forks * 0.3 + recencyFactor * 0.1`  
- ✅ Sort repositories by score  
- ✅ REST endpoint: `GET /api/repos?language=java&created_after=2024-01-01`  
- ✅ Export to JSON: `GET /api/repos/export?language=java&created_after=2024-01-01`  
- ✅ WireMock-based integration tests  
- ✅ Configuration externalized via `application.yml` and env vars  
- ✅ Logging: fetch size, scoring statistics, export path  

---

## Requirements
- Java 17  
- Maven 3.9+  
- GitHub Personal Access Token (PAT)  

---

## Configuration
Set environment variables:
```bash
export GITHUB_PAT=your_personal_access_token
```

or on Windows (cmd):
```bat
set GITHUB_PAT=your_personal_access_token
```

Default config (`src/main/resources/application.yml`):
```yaml
server:
  port: 8080

app:
  user-agent: github-score-app/1.0 (+your-email@example.com)

github:
  api:
    base-url: https://api.github.com
    version: 2022-11-28
    token: ${GITHUB_PAT}
```

---

## Run the Application
```bash
mvn spring-boot:run
```

Example request (fetch only):
```bash
curl "http://localhost:8080/api/repos?language=java&created_after=2024-01-01"
```

Example request (fetch + export to file):
```bash
curl "http://localhost:8080/api/repos/export?language=java&created_after=2024-01-01"
```

This will generate `repos.json` in the working directory.

---

## Tests
Run unit + integration tests:
```bash
mvn test
```

WireMock simulates GitHub API responses to verify:
- ETag caching  
- Conditional requests (`If-None-Match`)  
- Handling of `304 Not Modified`  

---

## Best Practices Followed (GitHub REST API)

This project implements the relevant best practices from GitHub’s REST API guidelines:

- ✅ **User-Agent header**: Custom `github-score-app/1.0`  
- ✅ **API versioning**: Uses `X-GitHub-Api-Version: 2022-11-28`  
- ✅ **Rate limit handling**: Retries using `Retry-After` and `X-RateLimit-Reset` headers  
- ✅ **Conditional requests**: ETag caching with `If-None-Match` / `304 Not Modified`  
- ✅ **Pagination**: Fetches up to 1000 repos (10 × 100)  
- ✅ **Selective fields**: Only required repository fields mapped to DTO  

---

## Logging

The service logs:  
- Language + date filters when fetching repos  
- Total repositories fetched  
- Average & max popularity scores  
- Export file path  

This makes debugging and evaluation easier.  

---

## Docker Support

You can build and run the app with Docker:

```bash
mvn clean package -DskipTests
docker build -t github-score-app .
docker run -p 8080:8080 -e GITHUB_PAT=your_personal_access_token github-score-app
```

---

## Notes & Limitations
- GitHub Search API only returns **1,000 results max**. This app fetches up to 10 pages × 100 results.  
- Popularity scoring can be adjusted in `PopularityScorer.java`.  
- For production, consider caching results in Redis or a database.  
