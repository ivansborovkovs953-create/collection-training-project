package lv.bootcamp.shelter.service;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.data.ShelterReportData;


import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
public class ReportExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public void writeReport(Path outputPath, ShelterReportData reportData) {
        ImportResult importResult = reportData.importResult();
        try (BufferedWriter bw = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            bw.write("=== Shelter Intake Report ===");
            bw.newLine();
            bw.write("Date generated: " + LocalDate.now().format(DATE_FORMATTER));
            bw.newLine();
            bw.newLine();

            bw.write("Total imported: " + importResult.allAnimals().size());
            bw.newLine();
            bw.write("Total skipped: " + importResult.skippedRows());
            bw.newLine();
            bw.newLine();

            bw.write("--- Unique species ---");
            bw.newLine();
            bw.write(String.join(", ", reportData.uniqueSpecies()));
            bw.newLine();
            bw.newLine();

            bw.write("--- Per-species breakdowns ---");
            bw.newLine();
            for (String species : reportData.uniqueSpecies()) {
                int total = reportData.animalsBySpecies().getOrDefault(species, List.of()).size();
                long vaccinated = reportData.vaccinatedPerSpecies().getOrDefault(species, 0L);
                bw.write(species + ": " + total + " total, " + vaccinated + " vaccinated");
                bw.newLine();
            }
            bw.newLine();

            bw.write("--- Oldest per species ---");
            bw.newLine();
            for (String species : reportData.uniqueSpecies()) {
                Animal oldest = reportData.oldestPerSpecies().get(species);
                if (oldest != null) {
                    bw.write(species + ": " + oldest.getName() + " (age " + oldest.getAge() + ")");
                    bw.newLine();
                }
            }
            bw.newLine();

            bw.write("--- Needs Vet input to determine age ---");
            bw.newLine();
            bw.write(String.join(", ", reportData.animalsNeedingVetInput()));
            bw.newLine();
            log.info("Report successfully written to {}", outputPath);
        } catch (IOException e) {
            log.error("Failed to write report to {}: {}", outputPath, e.getMessage(), e);
        }
    }
}
