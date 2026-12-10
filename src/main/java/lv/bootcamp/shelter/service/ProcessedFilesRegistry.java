package lv.bootcamp.shelter.service;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class ProcessedFilesRegistry {

    public Set<String> loadProcessedFiles(Path registryPath) {
        if (!Files.exists(registryPath)) {
            return new HashSet<>();
        }
        try {
            return Files.readAllLines(registryPath, StandardCharsets.UTF_8).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read processed files registry: " + registryPath, e);
        }
    }

    public void markAsProcessed(Path registryPath, String fileName) {
        try {
            Files.write(
                    registryPath,
                    List.of(fileName),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
            log.info("Added '{}' to processed files registry", fileName);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to update processed files registry: " + registryPath, e);
        }
    }
}