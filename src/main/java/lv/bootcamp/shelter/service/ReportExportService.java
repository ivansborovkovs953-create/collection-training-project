package lv.bootcamp.shelter.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.data.ShelterReportData;
import lv.bootcamp.shelter.util.DateFormats;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class ReportExportService {

    public void writeReport(Path outputPath, ShelterReportData reportData) {
        ImportResult importResult = reportData.importResult();
        try (BufferedWriter bw = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            bw.write("=== Shelter Intake Report ===");
            bw.newLine();
            bw.write("Date generated: " + LocalDate.now().format(DateFormats.DATE_FORMATTER));
            bw.newLine();
            bw.newLine();

            bw.write("Total imported: " + importResult.allAnimals().size());
            bw.newLine();
            bw.write("Total skipped: " + importResult.skippedRows());
            bw.newLine();
            if (!importResult.allSkippedAnimalsNumbers().isEmpty()) {
                String invalidRowsText = importResult.allSkippedAnimalsNumbers().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(", "));
                bw.write("Invalid row numbers: " + invalidRowsText);
                bw.newLine();
            }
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
                long unvaccinated = reportData.unvaccinatedPerSpecies().getOrDefault(species, 0L);
                bw.write(species + ": " + total + " total, " + vaccinated + " vaccinated " + unvaccinated + " unvaccinated");
                bw.newLine();
            }
            bw.newLine();

            bw.write("--- Oldest per species ---");
            bw.newLine();
            for (String species : reportData.uniqueSpecies()) {
                Animal oldest = reportData.oldestPerSpecies().get(species);
                if (oldest != null) {
                    bw.write(species + ": " + oldest.getName() + " (age " + oldest.getAge().orElse(0) + ")");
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
            throw new UncheckedIOException("Failed to write shelter report to file: " + outputPath, e);
        }
    }

    public void writeJsonReport(Path outputPath, ShelterReportData reportData) {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (src, typeOfSrc, context) -> new JsonPrimitive(src.toString()))
                .create();

        String json = gson.toJson(reportData);

        try {
            Files.writeString(outputPath, json, StandardCharsets.UTF_8);
            log.info("JSON report successfully written to {}", outputPath);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write JSON report to file: " + outputPath, e);
        }
    }
}
