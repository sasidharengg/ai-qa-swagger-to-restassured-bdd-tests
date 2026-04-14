package com.practice.skills;

import com.practice.model.GeneratedFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Writes a list of GeneratedFile records to disk under a base directory.
 */
public class FileWriterSkill {

    public void writeAll(List<GeneratedFile> files, String baseDir) throws IOException {
        for (GeneratedFile file : files) {
            Path target = Path.of(baseDir, file.relativePath().replace("/", java.io.File.separator));
            Files.createDirectories(target.getParent());
            Files.writeString(target, file.content(), StandardCharsets.UTF_8);
        }
    }

    public void printFileTree(List<GeneratedFile> files, String baseDir) {
        System.out.println("\n  " + baseDir + "/");
        for (int i = 0; i < files.size(); i++) {
            String prefix = (i == files.size() - 1) ? "  └── " : "  ├── ";
            System.out.println(prefix + files.get(i).relativePath());
        }
        System.out.println();
    }
}
