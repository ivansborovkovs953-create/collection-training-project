package lv.bootcamp.shelter.service;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class CsvImportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public ImportResult importAnimals(Path inputPath) {
        log.info("Starting import from {}", inputPath);

        List<Animal> allAnimals = new ArrayList<>();
        int skippedCount = 0;

        try (BufferedReader br = Files.newBufferedReader(inputPath, StandardCharsets.UTF_8)) {
            String header=br.readLine();

            String line;
            while ((line = br.readLine()) != null){
                Optional<Animal> animal = parseRow(line);
                if (    animal.isPresent()) {
                    allAnimals.add(animal.get());
                }
                else{
                    skippedCount++;
                }
            }
        } catch (IOException e) {
            log.error("Error while reading from{}: {}", inputPath,e.getMessage(), e);
        }
        return new ImportResult(allAnimals, skippedCount);
    }

    private Optional<Animal> parseRow(String line) {
        String[] parts = line.split(",", -1);

        if (parts.length < 5) {
            log.warn("Skipping malformed row: {}", line);
            return Optional.empty();
        }
        String name = parts[0].trim();
        String species = parts[1].trim();
        String ageRaw = parts[2].trim();
        String vaccinatedRaw = parts[3].trim();
        String dateRaw = parts[4].trim();

        if (name.isEmpty()) {
            log.warn("Skipping with missing required name: {}", line);
            return Optional.empty();
        }

        if (species.isEmpty()) {
            log.warn("Skipping with missing required species: {}", line);
            return Optional.empty();
        }

        Integer age = null;
        if (!ageRaw.isEmpty()) {
            try {
                age = Integer.parseInt(ageRaw);
                if (age <= 0) {
                    log.warn("Skipping with missing required age '{}' : {}", ageRaw, line);
                    return Optional.empty();
                }
            } catch (NumberFormatException e) {
                log.warn("Skipping row with invalid age '{}': {}", ageRaw, line);
                return Optional.empty();
            }
        }

        if (!vaccinatedRaw.equalsIgnoreCase("true") && !vaccinatedRaw.equalsIgnoreCase("false")) {
            log.warn("Skipping with missing required vaccinated raw '{}': {}",vaccinatedRaw, line);
            return Optional.empty();
        }
        boolean vaccinated = Boolean.parseBoolean(vaccinatedRaw);

        LocalDate intakeDate;
        try {
                intakeDate = LocalDate.parse(dateRaw, DATE_FORMATTER);
        }catch (DateTimeParseException e) {
            log.warn("Skipping row with invalid date '{}': {}", dateRaw, line);
            return Optional.empty();
        }
        return Optional.of(new Animal(name,species,age,vaccinated,intakeDate));
    }

}
