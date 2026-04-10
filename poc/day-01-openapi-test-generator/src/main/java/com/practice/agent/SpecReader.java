package com.practice.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads an OpenAPI spec file (YAML or JSON) from disk and returns its raw content.
 * The content is passed as-is to the LLM — no parsing needed since the LLM understands both formats.
 */
public class SpecReader {

    public String readSpec(String filePath) throws IOException {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            throw new IOException("Spec file not found: " + filePath);
        }
        System.out.println("Spec file size: " + Files.size(path) + " bytes");
        return Files.readString(path);
    }
}
