
# RMIT COSC2299 SEPT Major Project

# Group Information

## Group-P01-05

## Members
* Aliyah Santiano (s3946986)
* Antony Rajan (s3959789)
* Juliano Cicolani (s4003200)
* Fionn Roberton (s4007655)
* Sherin Shaji Thomas (s4022209)
* Jun Chan (s4058553)

## Records

* Github Repository: https://github.com/cosc2299-2025/team-project-group-p01-05
* Github Project Board: https://github.com/orgs/cosc2299-2025/projects/141
* Communication Tool: [Microsoft Teams](https://teams.microsoft.com/l/team/19%3AJQqv_P4zcHZknYHvSw_3ST8QsyY8DjIiAynUkhhVe2I1%40thread.tacv2/conversations?groupId=0cab2fb7-299a-489e-ad21-0cc853fca4cf&tenantId=d1323671-cdbe-4417-b4d4-bdb24b51316b)
* Major Project Presentation: [Powerpoint](https://rmiteduau.sharepoint.com/:p:/r/sites/SEPT-Group-P01-05/Shared%20Documents/General/P01_05_final_presentation.pptx?d=w156445022b03494c8aa00d543711bf9f&csf=1&web=1&e=8iyher)

See [Instructions](INSTRUCTIONS.md)

# EventHub Application - Quick Start Guide

## Prerequisites
- Docker and Docker Compose installed
- Java 17+ (optional, for local testing)

---

## Quick Start (3 Simple Steps)

### 1. Start the Application
```bash
docker compose --env-file compose.env up --build
```

### 2. Access the Application
- **Web App:** http://localhost:8080
- **Database Admin:** http://localhost:9000

### 3. Login to Test
| Username | Password | Role |
|----------|----------|------|
| admin | admin | Admin |
| manager | manager | Event Manager |
| participant | participant | Participant |

---

## Run Tests

### Run Tests Locally
```bash
./mvnw test
```

### Run Tests in Docker
```bash
docker compose run --rm --entrypoint "" web ./mvnw test
```

---

## Stop the Application

```bash
docker compose down
```

**To reset database (clean start):**
```bash
docker compose down -v
```

---

## Troubleshooting

**If something goes wrong:**
```bash
# Clean restart
docker compose down -v
docker compose build --no-cache
docker compose --env-file compose.env up
```

**Check logs:**
```bash
docker compose logs -f
```

---

## Database Access (Optional)

**Via Adminer:** http://localhost:9000

Login with:
- Server: `database`
- Username: `eventhubuser`
- Password: `cosc2299rmit`
- Database: `eventhubdb`

---

**Note:** First startup may take 2-3 minutes for database initialization.
