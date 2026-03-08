# GitHub Access Report Service

This is a Spring Boot application that connects to the GitHub API, retrieves the repositories for a given organization, and generates an aggregated report showing which users have access to which repositories.

## Architecture & Design Decisions
- **Spring WebFlux (Reactor)**: Chose non-blocking reactive API (`WebClient` vs `RestTemplate`) because gathering collaborators across *many* repositories involves significant network I/O. Reactive streams allow us to fetch collaborators for 100+ repositories concurrently without blocking threads, resulting in significantly faster response times.
- **Concurrent Maps**: Aggregating the mapping of users concurrently required thread-safe data structures like `ConcurrentHashMap`.
- **Pagination**: The GitHub API is paginated by default. The `GitHubClient` explicitly sets `per_page=100` and recursively queries pages to ensure we get all records.

## Requirements
- Java 21 or higher
- Maven 3.x
- A valid **GitHub Personal Access Token (PAT)**.

### How to get a GitHub PAT
1. Go to your GitHub Settings -> Developer settings -> Personal access tokens -> Tokens (classic).
2. Generate a new token. Ensure it has the `repo` scope so that it can read private repositories and organizational data.

## Running the Application

### 1. Set the Environment Variable
You must provide your GitHub token via the `GITHUB_TOKEN` environment variable so it isn't hardcoded.

**Windows (PowerShell):**
```powershell
$env:GITHUB_TOKEN="your_personal_access_token_here"
```

**Linux / Mac:**
```bash
export GITHUB_TOKEN="your_personal_access_token_here"
```

### 2. Build and Run
```bash
mvn clean package
java -jar target/github-access-report-0.0.1-SNAPSHOT.jar
```
Or simply use the Spring Boot maven plugin:
```bash
mvn spring-boot:run
```

## How to call the API endpoint

Once the application is running (by default on port 8080), you can request the access report for any GitHub organization:

```bash
curl -v "http://localhost:8080/api/v1/reports/access?org=spring-projects"
```

### Example Response
```json
{
  "organization": "spring-projects",
  "accessReports": [
    {
      "user": "alice",
      "repositories": [
        "spring-boot",
        "spring-framework"
      ]
    },
    {
      "user": "bob",
      "repositories": [
        "spring-boot"
      ]
    }
  ]
}
```

## Global Error Handling
The application captures typical GitHub API responses (like 401 Unauthorized for bad tokens, or 404 Not Found for missing organizations/permissions) and surfaces them as clean JSON error messages rather than stack traces.
