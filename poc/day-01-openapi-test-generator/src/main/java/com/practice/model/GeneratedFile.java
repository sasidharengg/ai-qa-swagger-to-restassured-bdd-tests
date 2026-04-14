package com.practice.model;

/**
 * Represents a single file to be written to disk.
 * Produced by generator agents and consumed by FileWriterAgent.
 */
public final class GeneratedFile {

    private final String relativePath;
    private final String content;

    public GeneratedFile(String relativePath, String content) {
        this.relativePath = relativePath;
        this.content = content;
    }

    public String relativePath() { return relativePath; }
    public String content()      { return content; }
}
