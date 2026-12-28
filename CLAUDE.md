# mas-diagnostics-services

## What it is

Backend service for vehicle diagnostics in the MAS application.

## Tech stack

- Java
- Gradle
- Spring Boot
- Spring Web
- Spring Validation
- Spring Boot Actuator
- JUnit Jupiter
- Mockito

## Project structure

```
project/                                      
├── application/                              # application layer
├── domain/                                   # domain layer
└── infrastructure/                           # infrastructure layer
```

## Code style

- Dependencies point inwards: `infrastructure` → `application` → `domain`.
- Keep Spring and contract DTOs only in `infrastructure`.
- Load and save the model via `domain/repository`; put other output in `application/port/out`.
- Adapters throw mas-core exceptions with the error message from the requirements.
- Unit-test only `application`, without Spring; adapters are verified by mas-autotests.
- No comments, except `// TODO:`.
- Do not concatenate strings with `+`.
- Do not hard-code values that a contract or configuration provides.
- Prefer the simplest solution that works.
- Never remove requirements or dependencies without asking.

## Key commands

```bash
./gradlew build
./gradlew :infrastructure:bootRun
./gradlew :infrastructure:bootJar && docker compose up -d --build
docker compose down
```

## Workflow

Stop only for commit message approval; then commit and continue automatically.

1. The user provides the requirements.
2. Red: write compiling but failing tests of `application` for the next requirement; mark stubs with `// TODO: Pending implementation`.
3. Propose a commit message.
4. Green: make the tests pass, then refactor.
5. Propose a commit message.
6. Implement the `infrastructure` layer
7. Add new external dependencies to `docker-compose.yml`; ensure `./gradlew build` passes and `docker compose up` starts the service healthy.
8. Propose a commit message.
9. Repeat from 2 until all requirements are done.
10. Add a repeating pattern to this file only if the code does not already show it.

## Git

- Commit messages follow `[<ticket>] <short description>`.
- Never commit without an approved commit message.
- Never push; after a commit, give the ready-to-run `git push` command.
