package org.bytebounty.app.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ReadFile {
    public static String readFile(String path) {
        // Create a Path object to resolve relative and absolute paths
        Path relativePath = Paths.get(path);
        Path absolutePath = relativePath.toAbsolutePath();
        try {
            String secret = new String(Files.readAllBytes(Paths.get(path)));
            return secret;
        } catch (IOException e) {
            throw new RuntimeException(
                String.format("Failed to read file. Relative path: '%s', Absolute path: '%s', Cause: %s",
            relativePath.toString(), absolutePath.toString(), e.getMessage()), e);
        }
    }
}