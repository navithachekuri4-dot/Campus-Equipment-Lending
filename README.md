# Campus Equipment Lending · Lab 03

One desk can manage many physical units. A unit has exactly one owner. Two units with the same name still have separate generated IDs. This lab covers the directory only.

## Start locally

Install a JDK (17 or 21 recommended), set JAVA_HOME and open PowerShell in the directory containing pom.xml. The Maven wrapper downloads Maven and dependencies on first use.

```powershell
java -version
.\mvnw.cmd clean package
java -jar target/campusequipmentlending-1.0.0.jar
```

On macOS or Linux use `sh mvnw clean package` for the build. Visit http://localhost:8080/api/profiles for the first read. An empty database returns a page with empty content. Stop with Ctrl+C. H2 stores the tables in ./data/lending.mv.db. Restart from the same folder to retain the data. Do not commit the database.

### Optional PostgreSQL

Create a database with `CREATE DATABASE campus_lending;` in pgAdmin. Give your database user permission to create tables there. In PowerShell run the following with your own credentials. This profile uses a separate database from H2.

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5433/campus_lending"
$env:DB_USER="postgres"
$env:DB_PASSWORD=Read-Host "Local PostgreSQL password" -MaskInput
java -jar target/campusequipmentlending-1.0.0.jar --spring.profiles.active=postgres
```

Use PowerShell 7.1+ for -MaskInput. Adjust the port to match your server. Hibernate creates or updates the lab tables on startup.

## Walkthrough

Import Lending.postman_collection.json and run in order against a fresh database. The collection saves the generated desk and unit IDs. Repeating the first POST against existing data should give 409. For manual requests use Content-Type application/json. Substitute actual IDs for the example 1.

1. POST /api/profiles

```json
{"name":"Media Lab Lending Desk","email":"media-desk@example.test","summary":"Camera and audio equipment","tags":["media"]}
```

2. POST /api/listings using the returned profile ID

```json
{"name":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}
```

3. Check the directory using these routes.

| Action | Profiles | Listings |
|---|---|---|
| Create | POST /api/profiles | POST /api/listings |
| List | GET /api/profiles | GET /api/listings |
| Retrieve | GET /api/profiles/1 | GET /api/listings/1 |
| Replace | PUT /api/profiles/1 | PUT /api/listings/1 |
| Partial update | PATCH /api/profiles/1 | PATCH /api/listings/1 |
| Exact tag | GET /api/profiles/search?tag=MeDiA | GET /api/listings/search?tag=CaMeRa |
| Desk inventory | — | GET /api/listings/by-owner/1 |

4. PUT uses the complete POST body with any desired edits. PATCH /api/listings/1 with `{"description":"Battery charged at desk"}` changes only the description. GET the unit again to confirm the original name, owner, tags and ID. PATCH /api/profiles/1 with `{"summary":"Camera kits and field recorders"}` likewise retains the email and tags.

## API decisions

- Each resource has separate create, replace, patch and response DTOs. Only responses include id. Listings expose ownerId to avoid embedding a desk object. A mandatory many-to-one foreign key enforces ownership. Changing ownerId transfers the unit after checking the new desk.
- PATCH DTOs use annotated fields so an omitted key leaves its value untouched. An explicit null is rejected with 400. An empty object preserves all values. The service validates the merged state using the replacement rules before writing.
- After trimming, names require 2–100 characters and summaries and descriptions require 5–1000. Supply 0–10 tags of 1–40 trimmed characters each. Send `[]` to clear tags. Contact emails must be valid and at most 254 characters. IDs must be positive. Tags represent categories. Sending tags replaces the whole set. Tags are trimmed, lowercased, deduplicated and returned sorted. The bound JPQL comparison matches a complete tag, so cam does not match camera.
- Emails are stored lowercase and protected by a unique constraint. The service checks for duplicates excluding the current row. Updating the same desk with its existing email is allowed.
- POST returns 201. Reads and updates return 200. Unmatched searches and known desks without units return a page with empty content. Invalid input returns 400, missing records or owners return 404, and duplicate email returns 409.

## Verification

After building, run `python verify.py` with Python 3.9+ and Java on PATH. This separate integration suite starts the packaged server on a temporary local port, writes to a temporary H2 file, stops the process and starts it again. It does not need the manual server or Postman. See target/verify.log for server diagnostics.

The Maven test phase simulates an unexpected exception. Its error log is expected. The test checks that the client receives only a safe 500 response. See verification.txt for the HTTP checks run on H2 with Java 21 using directly compiled classes.

## Pagination and errors

All five collection routes accept zero-based page (default 0) and size (1–100, default 10). Results are sorted by ID ascending. Try `GET /api/listings/search?tag=camera&page=0&size=5`. An unmatched search returns

```json
{"content":[],"page":0,"size":5,"totalElements":0,"totalPages":0,"first":true,"last":true}
```

A page beyond the last result keeps the matching totals and returns empty content. An unknown owner returns 404. Error responses include status, message, path and errors. The errors object maps invalid fields or parameters to messages and is empty for general failures.

## Submission

Copy the project contents into the existing Lab 02 repository, keeping its .git folder. Review changes with `git status`, commit and push. Use `git rev-parse HEAD` for the full pushed hash. Include your full name, SST email, SST roll number, repository URL and hash in the Lab 03 form.
