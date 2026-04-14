package com.practice.agents;

import com.practice.config.AgentConfig;
import com.practice.model.GeneratedFile;
import com.practice.skills.FileWriterSkill;

import java.util.List;

/**
 * Agent that writes all generated files to disk and prints a summary tree.
 */
public class FileWriterAgent {

    private final AgentConfig config;
    private final FileWriterSkill skill;

    public FileWriterAgent(AgentConfig config) {
        this.config = config;
        this.skill = new FileWriterSkill();
    }

    public void run(List<GeneratedFile> files) throws Exception {
        log("Writing " + files.size() + " file(s) to " + config.outputBaseDir + "/...");
        long t = System.currentTimeMillis();

        skill.writeAll(files, config.outputBaseDir);
        skill.printFileTree(files, config.outputBaseDir);

        log("All files written in " + (System.currentTimeMillis() - t) + "ms");
    }

    private void log(String msg) {
        System.out.println("[FILE WRITER]    " + msg);
    }
}
