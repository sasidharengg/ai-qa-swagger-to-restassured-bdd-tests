# AI Agentic Automation — LinkedIn POC Series

A collection of working POCs demonstrating **Agentic AI applied to QA and Test Automation**.  
Each folder under `poc/` maps to a LinkedIn post with a live demo.

**Stack:** Java 11 + Maven · Python · Gemini API  
**Author:** Sasidhar Nagandla

---

## POC Index

| # | Topic | Stack | Post |
|---|-------|-------|------|
| 01 | [OpenAPI → BDD/TDD Test Generator](poc/day-01-openapi-test-generator/) | Java + Gemini | 🔲 |

> More POCs added weekly — see [content-plan.md](content-plan.md) for the full roadmap.

---

## Quick Start (Day 01)

```bash
cd poc/day-01-openapi-test-generator

# 1. Add your Gemini API key
#    Edit src/main/resources/config.properties
#    Replace YOUR_GEMINI_API_KEY_HERE
#    Free key: https://aistudio.google.com/apikey

# 2. Set your Swagger URL (or keep the Petstore demo)
#    swagger.url=https://petstore.swagger.io/v2/swagger.json

# 3. Choose test style: bdd or tdd
#    test.style=bdd

# 4. Run
mvn compile exec:java

# Check output
ls generated-tests/bdd/
```

---

## Repository Structure

```
├── content-plan.md          # Full 30-day LinkedIn content roadmap
└── poc/
    └── day-01-openapi-test-generator/
        ├── pom.xml
        ├── specs/                     # Sample OpenAPI specs
        ├── docs/ARCHITECTURE.md       # Full architecture guide
        ├── generated-tests/           # AI-generated output (gitignored)
        └── src/main/java/com/practice/
            ├── Main.java
            ├── agents/                # OrchestratorAgent, BDDGeneratorAgent, TDDGeneratorAgent, ...
            ├── skills/                # GeminiClientSkill, SwaggerFetcherSkill, FileWriterSkill
            ├── instructions/          # Prompt builders for each artifact type
            ├── rules/                 # ConfigValidator, GenerationRules
            ├── config/                # AgentConfig
            └── model/                 # SpecSummary, GeneratedFile
```

---

## Prerequisites

- Java 11+
- Maven 3.8+
- Gemini API key ([free at aistudio.google.com](https://aistudio.google.com/apikey))
