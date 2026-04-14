package com.practice;

import com.practice.agents.OrchestratorAgent;
import com.practice.config.AgentConfig;
import com.practice.rules.ConfigValidator;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

/**
 * Application entry point.
 *
 * Run:
 *   mvn compile exec:java
 *   java -jar target/openapi-test-generator-1.0-SNAPSHOT.jar
 *
 * Config resolution order:
 *   1. config.properties in current working directory (allows editing without repackaging)
 *   2. config.properties on classpath (bundled in JAR)
 */
public class Main {

    public static void main(String[] args) {
        try {
            Properties props = loadConfig();
            AgentConfig config = new AgentConfig(props);
            ConfigValidator.validate(config);
            new OrchestratorAgent(config).run();
        } catch (IllegalArgumentException e) {
            // ConfigValidator already printed a friendly message
            System.exit(1);
        } catch (Exception e) {
            System.err.println("\nFATAL: " + e.getMessage());
            if (System.getProperty("debug") != null) e.printStackTrace();
            else System.err.println("  Run with -Ddebug for full stack trace.");
            System.exit(1);
        }
    }

    private static Properties loadConfig() throws Exception {
        Properties props = new Properties();

        // 1. Try filesystem first (allows override without repackaging)
        File fsConfig = new File("config.properties");
        if (fsConfig.exists()) {
            try (InputStream is = new FileInputStream(fsConfig)) {
                props.load(is);
                return props;
            }
        }

        // 2. Fall back to classpath (bundled in JAR / Maven resources)
        try (InputStream is = Main.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is == null) throw new RuntimeException("config.properties not found on classpath or working directory.");
            props.load(is);
        }
        return props;
    }
}
