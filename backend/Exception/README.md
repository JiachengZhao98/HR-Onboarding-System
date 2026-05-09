# Exception

Shared library module — **not a runnable service**. Provides common
exception types and a global error-handling configuration consumed by the
other services.

The packaged `application.yml` ships defaults (e.g. throw on no-handler-found,
disable static resource mappings) that any consumer inheriting this jar can
pick up.

## Use from another service

```xml
<dependency>
    <groupId>com.beaconfire</groupId>
    <artifactId>Exception</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

## Build & install locally

```bash
./mvnw clean install
```

This puts the artifact in your local `~/.m2` so dependent services can
resolve it.
