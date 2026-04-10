# AI Agentic Automation — LinkedIn POC Series

A collection of working POCs demonstrating **Agentic AI applied to QA and Test Automation**.  
Each folder under `poc/` maps to a LinkedIn post with a live demo.

**Stack:** Java 17 + Maven · Python · Gemini API  
**Author:** Sasidhar Nagandla

---

## POC Index

| # | Topic | Stack | Post |
|---|-------|-------|------|
| 01 | [OpenAPI → REST Assured Test Generator](poc/day-01-openapi-test-generator/) | Java + Gemini | 🔲 |

> More POCs added weekly — see [content-plan.md](content-plan.md) for the full roadmap.

---

## Quick Start (Day 01)

```bash
cd poc/day-01-openapi-test-generator

# 1. Add your Gemini API key
#    Edit src/main/resources/config.properties
#    Replace YOUR_GEMINI_API_KEY_HERE
#    Free key: https://aistudio.google.com/apikey

# 2. Build and run
mvn compile exec:java -Dexec.mainClass="com.practice.agent.OpenApiTestGenerator"

# 3. Check output
cat generated-tests/GeneratedApiTests.java
```

---

## Repository Structure

```
├── content-plan.md          # Full 30-day LinkedIn content roadmap
├── poc/
│   └── day-01-openapi-test-generator/
│       ├── pom.xml
│       ├── specs/           # Input: OpenAPI YAML/JSON specs
│       ├── generated-tests/ # Output: AI-generated Java test classes (gitignored)
│       └── src/main/java/com/practice/agent/
│           ├── OpenApiTestGenerator.java   # Entry point
│           ├── GeminiClient.java           # Gemini API integration
│           └── SpecReader.java             # Spec file loader
```

---

## Prerequisites

- Java 17+
- Maven 3.8+
- Gemini API key ([free at aistudio.google.com](https://aistudio.google.com/apikey))
