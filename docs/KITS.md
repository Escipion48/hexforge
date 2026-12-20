# Adapter kits

A kit builds the infrastructure for one adapter technology. The core generates domain and application; kits generate the edges. A kit is a Java class implementing `AdapterKit` plus its templates, discovered through `ServiceLoader`, so a new kit is a new jar, not a fork.

```java
public interface AdapterKit {
    String id();                         // "jpa", "rest", ...
    Direction direction();               // IN or OUT
    List<Diagnostic> validate(ModuleModel module, AdapterModel adapter);
    List<GeneratedFile> generate(ModuleModel module, AdapterModel adapter, ProjectSettings settings);
    List<GeneratedFile> generateTests(ModuleModel module, AdapterModel adapter, ProjectSettings settings);
}
```

## Planned kits

| Kit | Direction | Generates | Milestone |
|---|---|---|---|
| `rest` | in | controller, requests, responses, exception handler, access rules, controller tests | M3 (MVP) |
| `jpa` | out | JPA entities, Spring Data repo, port adapter, Liquibase changeset, Testcontainers PostgreSQL test | M3 (MVP) |
| `event-listener` | in | `@ApplicationModuleListener` handler of another module's event, calling a use case | M7 |
| `event-publisher` | out | port + adapter publishing domain events via `ApplicationEventPublisher` | M7 |
| `s3` | out | object storage port adapter (AWS SDK v2), Testcontainers test | M8 |
| `mongo` | out | document mapping + Spring Data Mongo adapter | M8 |
| `scheduled` | in | `@Scheduled` trigger calling a use case | M8 |

## Kit rules

- A kit may only write under `infrastructure/adapter/<in|out>/<kit-package>` of the module, plus `resources/` paths it declares.
- A kit never changes domain or application code. If it needs something from them (e.g. a finder), it declares it in `validate` and the core adds it to the port.
- Every kit ships golden tests and is part of the sample-project integration test.
