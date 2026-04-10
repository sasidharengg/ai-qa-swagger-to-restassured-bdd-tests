# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Structure

```
Practice/
├── content-plan.md                        # LinkedIn post schedule (update status as posts go live)
└── poc/
    └── day-01-openapi-test-generator/     # Day 1 POC — Java Maven project
```

## POC: day-01-openapi-test-generator

**What it does:** Reads an OpenAPI YAML spec, sends it to Gemini, and generates a REST Assured + JUnit 5 Java test class.

### Commands

```bash
cd poc/day-01-openapi-test-generator

# Build
mvn compile

# Run (uses specs/sample-api.yaml by default)
mvn compile exec:java -Dexec.mainClass="com.practice.agent.OpenApiTestGenerator"

# Run with a custom spec
mvn compile exec:java -Dexec.mainClass="com.practice.agent.OpenApiTestGenerator" -Dspec=path/to/your-api.yaml
```

### Setup

1. Get a free Gemini API key from https://aistudio.google.com/apikey
2. Open `src/main/resources/config.properties`
3. Replace `YOUR_GEMINI_API_KEY_HERE` with your key

### Architecture

```
config.properties          ← API key + model + paths (never commit with real key)
specs/sample-api.yaml      ← input OpenAPI spec (swap with any real spec)
generated-tests/           ← output directory (gitignored)

OpenApiTestGenerator.java  ← main() — orchestrates the flow
SpecReader.java            ← reads spec file from disk
GeminiClient.java          ← calls Gemini REST API, builds prompt, parses response
```

Flow: `main()` → `SpecReader.readSpec()` → `GeminiClient.generateTestCases()` → save to `generated-tests/GeneratedApiTests.java`
