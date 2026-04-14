package com.practice.instructions;

import com.practice.config.AgentConfig;
import com.practice.model.SpecSummary;

public class BDDFeatureInstruction {

    public static String build(SpecSummary spec, AgentConfig config) {
        return "You are an expert QA engineer specialising in BDD with Cucumber and Gherkin.\n\n"
            + "Generate a comprehensive Gherkin feature file for the API described in the OpenAPI specification below.\n\n"
            + "Requirements:\n"
            + "- Use Feature, Background, Scenario, and Scenario Outline as appropriate\n"
            + "- Cover EVERY endpoint and HTTP method defined in the spec\n"
            + "- For each endpoint include at minimum:\n"
            + "    * One happy-path scenario (valid inputs, expected 2xx response)\n"
            + "    * One error scenario (invalid input, missing param, wrong ID — use 4xx codes from the spec)\n"
            + "- Use descriptive scenario names (e.g., 'User retrieves a list of all users successfully')\n"
            + "- Add @smoke tag to happy-path scenarios and @regression to error scenarios\n"
            + "- Use Background for common setup (base URL, content-type header)\n"
            + "- Use concrete example values in steps, not generic placeholders\n"
            + "- Output ONLY the raw .feature file content — no markdown fences, no explanations\n\n"
            + "API Title : " + spec.title() + "\n"
            + "Base URL  : " + spec.baseUrl() + "\n\n"
            + "OpenAPI Specification:\n"
            + spec.rawContent();
    }
}
