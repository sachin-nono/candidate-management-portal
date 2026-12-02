# Database Schema Management

The Candidate Management Portal uses version-controlled MySQL SQL scripts for manual database schema management.

## Directory Structure

- `schema/` — Initial database schema scripts.
- `changes/` — Reserved for future incremental schema changes.

## Available Scripts

| Script | Purpose |
|---|---|
| 001_create_candidates_table.sql | Creates the initial candidates table |

## Development Database Initialization

Execute from the project root:

```bash
mysql -h 127.0.0.1 -P 3306 \
-u candidate_migrator -p candidate_management \
< database/schema/001_create_candidates_table.sql
```

## Test Database Initialization

Execute from the project root using an authorized administrator account:

```bash
mysql -h 127.0.0.1 -P 3306 \
-u root -p candidate_management_test \
< database/schema/001_create_candidates_table.sql
```
