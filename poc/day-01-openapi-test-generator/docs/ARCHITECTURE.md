# AI QA Test Generator — Architecture Guide

A multi-agent Java tool that reads a Swagger/OpenAPI spec (from a URL or file) and uses the Gemini LLM to generate a complete, ready-to-use test suite — either BDD (Cucumber + REST Assured) or TDD (TestNG + REST Assured) — driven entirely by `config.properties`.

---

## Quick Start

```bash
cd poc/day-01-openapi-test-generator

# 1. Set your Gemini API key in config.properties
#    gemini.api.key=YOUR_KEY_HERE
#    Get a free key: https://aistudio.google.com/apikey

# 2. Set your Swagger URL (or a local file path)
#    swagger.url=https://petstore.swagger.io/v2/swagger.json

# 3. Choose test style
#    test.style=bdd   (or tdd)

# 4. Run
mvn compile exec:java

# Or build a fat JAR and run anywhere
mvn package
java -jar target/openapi-test-generator-1.0-SNAPSHOT.jar
```

Generated files appear in `generated-tests/bdd/` or `generated-tests/tdd/`.

---

## Configuration Reference

| Property | Default | Description |
|---|---|---|
| `gemini.api.key` | *(required)* | Gemini API key |
| `gemini.model` | `gemini-1.5-pro` | Gemini model name |
| `swagger.url` | — | URL to Swagger/OpenAPI spec (takes priority over file) |
| `swagger.file.path` | `specs/sample-api.yaml` | Local spec file path (used when URL is blank) |
| `test.style` | `bdd` | `bdd` or `tdd` |
| `bdd.runner.type` | `junit5` | `junit5` or `junit4` |
| `bdd.generate.pojos` | `true` | Generate POJO classes from schemas |
| `bdd.generate.runner` | `true` | Generate Cucumber runner class |
| `bdd.base.package` | `com.generated.tests` | Base package for BDD output |
| `tdd.generate.pojos` | `true` | Generate POJO classes from schemas |
| `tdd.generate.helpers` | `true` | Generate REST Assured helper class |
| `tdd.base.package` | `com.generated.tests` | Base package for TDD output |
| `output.base.dir` | `generated-tests` | Root directory for all output files |
| `agent.verbose` | `true` | Print detailed agent progress to console |
| `agent.max.retries` | `2` | Retry count on Gemini API failures |

---

## Architecture Diagram

```
config.properties
       │
       ▼
    Main.java
       │  loads AgentConfig
       │  runs ConfigValidator
       ▼
OrchestratorAgent
       │
       ├──▶ SpecFetcherAgent
       │         └── SwaggerFetcherSkill   (HTTP GET or file read)
       │
       ├──▶ SpecAnalyzerAgent
       │         └── SnakeYAML / Jackson   (no LLM — extracts title, baseUrl, etc.)
       │
       ├──▶ BDDGeneratorAgent  (if test.style=bdd)
       │    │     └── GeminiClientSkill
       │    │
       │    │   [1] BDDFeatureInstruction   → feature file
       │    │   [2] BDDStepDefInstruction   → step defs  (uses feature content ↑)
       │    │   [3] BDDPojoInstruction      → POJOs
       │    │   [4] BDDRunnerInstruction    → Cucumber runner
       │    │
       │    └── List<GeneratedFile>
       │
       ├──▶ TDDGeneratorAgent  (if test.style=tdd)
       │    │     └── GeminiClientSkill
       │    │
       │    │   [1] TDDTestInstruction      → TestNG test class
       │    │   [2] BDDPojoInstruction      → POJOs  (reused)
       │    │   [3] TDDHelperInstruction    → REST Assured helper
       │    │
       │    └── List<GeneratedFile>
       │
       └──▶ FileWriterAgent
                 └── FileWriterSkill       (writes files to disk)
```

---

## Package Responsibilities

| Package | What lives here | Key rule |
|---|---|---|
| `agents/` | High-level workflow steps — one agent per responsibility | Agents orchestrate; they don't contain prompts or raw I/O logic |
| `skills/` | Reusable infrastructure — HTTP, file I/O, LLM transport | Skills are stateless utilities; they don't know about test styles |
| `instructions/` | Prompt construction — one class per artifact type | Pure static methods; never call Gemini; accept only `SpecSummary` + `AgentConfig` |
| `rules/` | Validation and policy decisions | No side effects other than throwing on invalid config |
| `config/` | Configuration loading and typing | `AgentConfig` is immutable; all fields are `public final` |
| `model/` | Value objects passed between agents | Immutable; no business logic except `SpecSummary.classNamePrefix()` |

---

## Agent Execution Flow

1. **Main** loads `config.properties` (filesystem first, then classpath fallback), constructs `AgentConfig`, calls `ConfigValidator`.
2. **OrchestratorAgent** prints the banner and starts the pipeline.
3. **SpecFetcherAgent** calls `SwaggerFetcherSkill` — fetches from URL or reads from file, returns raw YAML/JSON string.
4. **SpecAnalyzerAgent** parses the spec with SnakeYAML (YAML) or Jackson (JSON). Extracts `title`, `version`, `baseUrl`, `endpointCount`. No LLM call.
5. **BDDGeneratorAgent** or **TDDGeneratorAgent** makes sequential Gemini calls. Each call builds a prompt via the matching `Instruction` class and invokes `GeminiClientSkill.generateWithRetry()`.
6. **FileWriterAgent** calls `FileWriterSkill.writeAll()` to create directories and write each file, then prints a file tree summary.

---

## BDD Output Structure

Generated when `test.style=bdd`:

```
generated-tests/
└── bdd/
    ├── features/
    │   └── PetstoreApi.feature          ← Gherkin scenarios for all endpoints
    ├── stepdefs/
    │   └── PetstoreApiSteps.java        ← REST Assured step definitions (matches feature exactly)
    ├── pojos/
    │   ├── Pet.java                     ← One POJO per schema in the spec
    │   └── Order.java
    └── runner/
        └── CucumberRunner.java          ← JUnit 5 or JUnit 4 runner class
```

**Dependencies to add to your test project's pom.xml:**
```xml
<dependency>
    <groupId>io.rest-assured</groupId>
    <artifactId>rest-assured</artifactId>
    <version>5.4.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-java</artifactId>
    <version>7.18.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-junit-platform-engine</artifactId>
    <version>7.18.0</version>
    <scope>test</scope>
</dependency>
```

---

## TDD Output Structure

Generated when `test.style=tdd`:

```
generated-tests/
└── tdd/
    ├── tests/
    │   └── PetstoreApiTest.java         ← TestNG test class, one @Test per operation
    ├── pojos/
    │   └── Pet.java
    └── helpers/
        └── PetstoreApiHelper.java       ← REST Assured helper methods per endpoint
```

**Dependencies to add:**
```xml
<dependency>
    <groupId>io.rest-assured</groupId>
    <artifactId>rest-assured</artifactId>
    <version>5.4.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testng</groupId>
    <artifactId>testng</artifactId>
    <version>7.10.2</version>
    <scope>test</scope>
</dependency>
```

---

## Key Design Decisions

**1. Step defs depend on feature content**
`BDDStepDefInstruction` receives the already-generated feature file text and injects it into the prompt. This guarantees `@Given/@When/@Then` annotations match the exact step text — eliminating Cucumber "undefined step" failures.

**2. SpecAnalyzerAgent uses no LLM**
Spec metadata (title, baseUrl, endpoint count) is extracted with SnakeYAML/Jackson — deterministic, instant, and free. The LLM only sees the raw spec content in generation prompts.

**3. GeminiClientSkill.generate(prompt) is generic**
The skill is pure transport. All prompt construction lives in `instructions/`. This means swapping Gemini for another LLM only requires changing one class.

**4. POJO splitting via delimiter**
Prompts instruct Gemini to prefix each class with `--- FILE: ClassName.java ---`. The generator splits on this delimiter so each schema gets its own file. Falls back to a single `Models.java` if Gemini ignores the instruction.

**5. config.properties filesystem-first loading**
`Main` checks for `config.properties` in the working directory before the classpath. This lets you edit config without repackaging the JAR — useful for switching between specs or test styles quickly.

---

## Extending the Tool

### Add a new test style (e.g., `pytest`)

1. Add `pytest.generate.xxx=true` properties to `config.properties`
2. Create `instructions/PytestTestInstruction.java` with a `build()` method
3. Create `agents/PytestGeneratorAgent.java` following the same pattern as `BDDGeneratorAgent`
4. Add `config.isPytest()` to `AgentConfig`
5. Add a branch in `OrchestratorAgent.run()` for `config.isPytest()`
6. Add `pytest` to `GenerationRules` if you need conditional artifact lists

### Swap the LLM (e.g., use Claude instead of Gemini)

Only `GeminiClientSkill.java` needs to change:
- Update the API endpoint URL
- Update `buildRequestJson()` to match the new API's request format
- Update `extractAndClean()` to parse the new API's response format

Everything else — agents, instructions, rules — remains unchanged.

---

## Dependencies

| Library | Version | Used by |
|---|---|---|
| `jackson-databind` | 2.17.0 | GeminiClientSkill (JSON request/response), SpecAnalyzerAgent (JSON spec parsing) |
| `snakeyaml` | 2.2 | SpecAnalyzerAgent (YAML spec parsing) |
| `rest-assured` | 5.4.0 | Generated test files only (`provided` scope) |
| `cucumber-java` | 7.18.0 | Generated BDD step defs only (`provided` scope) |
| `cucumber-junit-platform-engine` | 7.18.0 | Generated BDD runner only (`provided` scope) |
| `testng` | 7.10.2 | Generated TDD test files only (`provided` scope) |
| `junit-jupiter-api` | 5.10.2 | Generated BDD JUnit 5 runner only (`provided` scope) |
