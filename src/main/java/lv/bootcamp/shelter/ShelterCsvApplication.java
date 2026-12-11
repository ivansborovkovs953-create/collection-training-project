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

    private static final CsvImportService importService = new CsvImportService();
    private static final ShelterAnalyticsService analyticsService = new ShelterAnalyticsService();
    private static final ReportExportService reportExportService = new ReportExportService();
    private static final ProcessedFilesRegistry registry = new ProcessedFilesRegistry();

    public static void main(String[] args) {
        Path directoryPath = Path.of("src", "main", "resources", "data");
        Path registryPath = Path.of("output", "processed-files.txt");

        Set<String> processedFiles = registry.loadProcessedFiles(registryPath);
        List<Path> csvFiles = findCsvFiles(directoryPath);

        for (Path inputPath : csvFiles) {
            processFile(inputPath, registryPath, processedFiles);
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

    private static void processFile(Path inputPath, Path registryPath, Set<String> processedFiles){

        String inputFileName = inputPath.getFileName().toString();

        if (processedFiles.contains(inputFileName)) {
            log.info("File '{}' has already been processed. Skipping.", inputFileName);
            return;
        }

        ReportPaths paths = buildReportPaths(inputFileName);

        ImportResult importResult = importService.importAnimals(inputPath);
        ShelterReportData reportData = analyticsService.buildReportData(importResult);

        reportExportService.writeReport(paths.textPath(), reportData);
        reportExportService.writeJsonReport(paths.jsonPath(), reportData);

        registry.markAsProcessed(registryPath, inputFileName);
        processedFiles.add(inputFileName);
    }

    private record ReportPaths(Path textPath, Path jsonPath){}

    private static ReportPaths buildReportPaths(String inputFileName){

        String timestamp = LocalDateTime.now().format(DateFormats.FILE_TIMESTAMP_FORMATTER);

        String baseName = inputFileName.replaceFirst("\\.csv$", "");
        String reportFileName = "upload-report-" + baseName + "-" + timestamp + ".txt";
        String jsonFileName = "upload-json-" + baseName + "-" + timestamp + ".json";

        Path outputPath = Path.of("output", reportFileName);
        Path jsonOutputPath = Path.of("output", jsonFileName);

        return new ReportPaths(outputPath, jsonOutputPath);
    }
}
