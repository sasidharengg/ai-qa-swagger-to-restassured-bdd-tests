package com.practice.rules;

import com.practice.config.AgentConfig;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Validates AgentConfig before the pipeline starts.
 * Throws IllegalArgumentException with a clear fix instruction on any problem.
 */
public class ConfigValidator {

    public static void validate(AgentConfig config) {
        checkApiKey(config);
        checkTestStyle(config);
        checkInput(config);
    }

    private static void checkApiKey(AgentConfig config) {
        String key = config.geminiApiKey;
        if (key == null || key.isBlank() || key.equals("YOUR_GEMINI_API_KEY_HERE")) {
            fail("gemini.api.key",
                 "API key is not set or still contains the placeholder.",
                 "Get a free key at https://aistudio.google.com/apikey and set it in config.properties");
        }
    }

    private static void checkTestStyle(AgentConfig config) {
        if (!config.isBdd() && !config.isTdd()) {
            fail("test.style",
                 "Value '" + config.testStyle + "' is not supported.",
                 "Set test.style to 'bdd' or 'tdd' in config.properties");
        }
    }

    private static void checkInput(AgentConfig config) {
        if (config.useUrl()) return; // URL takes priority — no further check needed

        if (config.swaggerFilePath == null || config.swaggerFilePath.isBlank()) {
            fail("swagger.url / swagger.file.path",
                 "Neither swagger.url nor swagger.file.path is set.",
                 "Set swagger.url to a Swagger/OpenAPI URL, or set swagger.file.path to a local file path");
        }

        if (!Files.exists(Path.of(config.swaggerFilePath))) {
            fail("swagger.file.path",
                 "File not found: " + config.swaggerFilePath,
                 "Check the path is correct and the file exists, or set swagger.url instead");
        }
    }

    private static void fail(String key, String problem, String fix) {
        String msg = "\n  ERROR: [" + key + "] " + problem +
                     "\n  Fix:   " + fix + "\n";
        System.err.println(msg);
        throw new IllegalArgumentException(msg);
    }
}
