package lv.bootcamp.shelter;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.service.CsvImportService;
import lv.bootcamp.shelter.service.ProcessedFilesRegistry;
import lv.bootcamp.shelter.service.ReportExportService;
import lv.bootcamp.shelter.service.ShelterAnalyticsService;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.data.ShelterReportData;
import lv.bootcamp.shelter.util.DateFormats;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@Slf4j
public class ShelterCsvApplication {

    public static void main(String[] args) {
        Path directoryPath = Path.of("src", "main", "resources", "data");
        Path registryPath = Path.of("output", "processed-files.txt");

        CsvImportService importService = new CsvImportService();
        ShelterAnalyticsService analyticsService = new ShelterAnalyticsService();
        ReportExportService reportExportService = new ReportExportService();
        ProcessedFilesRegistry registry = new ProcessedFilesRegistry();

        Set<String> processedFiles = registry.loadProcessedFiles(registryPath);
        List<Path> csvFiles = findCsvFiles(directoryPath);

        for (Path inputPath : csvFiles) {
            String inputFileName = inputPath.getFileName().toString();

            if (processedFiles.contains(inputFileName)) {
                log.info("File '{}' has already been processed. Skipping.", inputFileName);
                continue;
            }

            String timestamp = LocalDateTime.now().format(DateFormats.FILE_TIMESTAMP_FORMATTER);
            String baseName = inputFileName.replaceFirst("\\.csv$", "");
            String reportFileName = "upload-report-" + baseName + "-" + LocalDateTime.now().format(DateFormats.FILE_TIMESTAMP_FORMATTER) + ".txt";
            Path outputPath = Path.of("output", reportFileName);
            Path jsonOutputPath = Path.of("output", "upload-report-" + baseName + "-" + timestamp + ".json");

            ImportResult importResult = importService.importAnimals(inputPath);
            ShelterReportData reportData = analyticsService.buildReportData(importResult);
            reportExportService.writeReport(outputPath, reportData);
            reportExportService.writeJsonReport(jsonOutputPath, reportData);

            registry.markAsProcessed(registryPath, inputFileName);
            processedFiles.add(inputFileName);
        }
    }

    public static List<Path> findCsvFiles(Path directoryPath) {
        try (Stream<Path> paths = Files.walk(directoryPath)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".csv"))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to scan directory: " + directoryPath, e);
        }
    }
}
