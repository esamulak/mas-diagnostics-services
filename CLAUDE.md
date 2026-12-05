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
project/                                      # packages: pl.es8it.mas.diagnostics.<layer>
├── application/                              # data, port/in, port/out, service
├── domain/                                   # event, exception, model, predicate, repository, service
└── infrastructure/                           # adapter/{messaging,persistence,web}/<technology>, config
```

## Code style

- Depend only inwards: `infrastructure` → `application` → `domain`.
- Load and save the model via `domain/repository`.
- Put use cases in `port/in` as `...Service`, implemented by `...ServiceImpl` in `application/service`; other output in `port/out`.
- Name `application/data` classes `...Input` and `...Output`.
- Keep Spring and contract DTOs in `infrastructure`, `@Bean` methods in `infrastructure/config`.
- Validate contract DTOs with jakarta `Validator`.
- Map enums by name: `valueOf(source.name())`.
- Implement contract `...Api` interfaces as `...Controller` in `adapter/web/rest`.
- Implement `port/out` as `...<Technology>Adapter` in `adapter/<kind>/<technology>`, created by `@Bean` in the shared `infrastructure/config/AdapterConfiguration`.
- Throw mas-core exceptions from adapters, with the error message from the requirements.
- Configure in `application.yml` under `mas.*`, with env vars for external systems.
- Unit-test only application logic, without Spring, with BDDMockito.
- Prefer the simplest solution that works.
- Don't write comments except `// TODO:`.
- Mark stubbed code in the Red step with `// TODO: Pending implementation`.
- Don't concatenate strings with `+`.
- Don't hard-code values from contracts or configuration.
- Ask before removing requirements or dependencies.

## Key commands

```bash
./gradlew build
./gradlew :application:test
./gradlew :infrastructure:bootRun
```

## Workflow

Stop only for commit message approval; then commit and continue automatically.

1. The user provides the requirements.
2. Red: write compiling but failing tests of the application logic for the next requirement.
3. Propose a commit message.
4. Green: make the tests pass.
5. Refactor with all tests green.
6. Propose a commit message.
7. Implement the adapters in `infrastructure`.
8. Ensure `./gradlew build` passes.
9. Add every repeating pattern to this file.
10. Propose a commit message.
11. Repeat from 2 until all requirements are done.

## Git

- Commit messages follow `[<ticket>] <short description>`.
- Never commit without an approved commit message.
- Never push.

## Do not touch
