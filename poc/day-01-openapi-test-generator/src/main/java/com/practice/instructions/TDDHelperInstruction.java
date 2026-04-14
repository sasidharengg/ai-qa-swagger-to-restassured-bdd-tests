package com.practice.instructions;

import com.practice.config.AgentConfig;
import com.practice.model.SpecSummary;

public class TDDHelperInstruction {

    public static String build(SpecSummary spec, AgentConfig config) {
        return "You are a senior Java automation engineer.\n\n"
            + "Generate a REST Assured API helper/service class for the API described below.\n\n"
            + "Requirements:\n"
            + "- One helper method per endpoint operation (e.g., getUser(int id), createUser(CreateUserRequest req))\n"
            + "- Each method should return the REST Assured Response object\n"
            + "- Build a reusable RequestSpecification using RestAssured.given()\n"
            + "- Use the base URL: \"" + spec.baseUrl() + "\"\n"
            + "- Import POJOs from " + config.tddBasePackage + ".pojos for request body parameters\n"
            + "- Use the package: " + config.tddBasePackage + ".helpers\n"
            + "- Class name: " + spec.classNamePrefix() + "Helper\n"
            + "- Output ONLY the Java class — no markdown fences, no explanations\n\n"
            + "OpenAPI Specification:\n"
            + spec.rawContent();
    }
}
