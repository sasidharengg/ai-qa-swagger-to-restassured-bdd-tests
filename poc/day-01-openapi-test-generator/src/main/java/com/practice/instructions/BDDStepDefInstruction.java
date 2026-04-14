package com.practice.instructions;

import com.practice.config.AgentConfig;
import com.practice.model.SpecSummary;

public class BDDStepDefInstruction {

    public static String build(SpecSummary spec, String featureContent, AgentConfig config) {
        return "You are an expert Java automation engineer specialising in REST Assured and Cucumber step definitions.\n\n"
            + "Generate a Java step definition class for the Gherkin feature file provided below.\n\n"
            + "Requirements:\n"
            + "- Use REST Assured 5.x with io.restassured.RestAssured\n"
            + "- Annotate each step with EXACTLY the step text from the feature file using @Given, @When, @Then\n"
            + "- Store the last response in an instance variable: private Response response;\n"
            + "- Use the base URL: private static final String BASE_URI = \"" + spec.baseUrl() + "\";\n"
            + "- Assert status codes, response body fields, and Content-Type in @Then steps\n"
            + "- Use the package: " + config.bddBasePackage + ".stepdefs\n"
            + "- Import POJOs from " + config.bddBasePackage + ".pojos if request body is needed\n"
            + "- Output ONLY the Java class — no markdown fences, no explanations\n\n"
            + "Feature file to implement:\n"
            + featureContent + "\n\n"
            + "OpenAPI Specification (for reference):\n"
            + spec.rawContent();
    }
}
