# gp-runtime-sdk · Java Quickstart

A minimal Maven project showing how to use the [Govplane Runtime SDK](https://central.sonatype.com/artifact/com.govplane/gp-runtime-sdk) in a Java 21 application.

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 21 +    |
| Maven | 3.9 +  |

---

## Setup

**1. Clone this repository:**

```bash
git clone https://github.com/govplane/gp-runtime-sdk-quickstart-java.git
cd gp-runtime-sdk-quickstart-java
```

**2. Set your credentials:**

```bash
export GP_BASE_URL=https://YOUR_TENANT.runtime.govplane.com/proj_YOUR_ID/prod
export GP_RUNTIME_KEY=gprtk_YOUR_KEY
```

You can find both values in the Govplane dashboard under **Runtime → Keys**.

**3. Run:**

```bash
mvn compile exec:exec
```

Maven downloads the SDK and all dependencies automatically on first run. No local SDK build required.

---

## What it does

The example runs through the full SDK lifecycle:

1. **Configure** the client with your base URL and runtime key
2. **Start** background bundle polling
3. **Warm start** — block until the first policy bundle is received
4. **Evaluate** a policy decision (`api / public / process-order`) with a sample context
5. **Print** the decision variant and details
6. **Evaluate with trace** to inspect the full decision trace
7. **Stop** cleanly

Expected output:
```
[status] warming_up
Warming up…
[status] ok
[update] etag=abc123 version=42
Warm.
ALLOW  policy=default rule=allow-all
Decision: allow
Trace ID: trc_...
Winner:   ...
Stopped.
```

---

## Project structure

```
.
├── pom.xml                                         # Maven project — declares SDK dependency
└── src/main/java/com/example/
    └── QuickstartExample.java                      # Example entry point
```

---

## Dependency

The only dependency is the SDK itself — Jackson is resolved automatically as a transitive dependency:

```xml
<dependency>
    <groupId>com.govplane</groupId>
    <artifactId>gp-runtime-sdk</artifactId>
    <version>0.1.1</version>
</dependency>
```

---

## Customising the example

Edit the `Target` and context map in `QuickstartExample.java` to match your own policies:

```java
Target target = new Target("service", "resource", "action");
Map<String, Object> ctx = Map.of(
    "plan",    "enterprise",
    "country", "US"
);
```

For a full list of configuration options and decision types, see the [SDK README](https://github.com/govplane/gp-runtime-sdk).

---

## License

MIT
