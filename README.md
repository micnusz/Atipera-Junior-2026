#  Atipera Junior 2026

## Tech Stack

- Java 25
- Spring Boot 4
- Gradle (Kotlin DSL)
- WireMock

## API Specification

### Get user repositories

GET /api/{username}/repositories

### Success Response (200)

```json
[
  {
    "repositoryName": "repositoryName",
    "ownerLogin": "ownerLogin",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "commitSha"
      }
    ]
  }
]
```

## Error Handling

### User not found (404)

```json
{
  "status": 404,
  "message": "User: {username} not found."
}
```

## Service Layer

GitHub endpoints:
- /users/{username}/repos
- /repos/{owner}/{repo}/branches

## Build & Run

./gradlew bootRun

## Tests

./gradlew test