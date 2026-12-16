package com.iks.books.importer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Liest periodisch alle JSON-Dateien aus einem Verzeichnis, schickt sie per POST an die
 * Buch-Schnittstelle und löscht die Datei nach erfolgreichem Import.
 *
 * <p>Eine Datei darf ein einzelnes Buch-Objekt oder ein Array von Buch-Objekten enthalten.
 */
@Component
public class BookImportJob {

    private static final Logger log = LoggerFactory.getLogger(BookImportJob.class);

    private final Path directory;
    private final String targetUrl;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public BookImportJob(@Value("${books.import.directory}") String directory,
                         @Value("${books.import.url}") String targetUrl,
                         ObjectMapper objectMapper) {
        this.directory = Path.of(directory);
        this.targetUrl = targetUrl;
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedRateString = "${books.import.interval}")
    public void importBooks() {
        if (!Files.isDirectory(directory)) {
            log.warn("Import-Verzeichnis {} existiert nicht", directory.toAbsolutePath());
            return;
        }

        List<Path> files;
        try (Stream<Path> entries = Files.list(directory)) {
            files = entries
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
                    .filter(Files::isRegularFile)
                    .sorted()
                    .toList();
        } catch (IOException e) {
            log.error("Import-Verzeichnis {} kann nicht gelesen werden", directory.toAbsolutePath(), e);
            return;
        }

        for (Path file : files) {
            importFile(file);
        }
    }

    private void importFile(Path file) {
        try {
            JsonNode root = objectMapper.readTree(file.toFile());
            List<JsonNode> books = root.isArray() ? readArray(root) : List.of(root);

            for (JsonNode book : books) {
                restClient.post()
                        .uri(targetUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(objectMapper.writeValueAsString(book))
                        .retrieve()
                        .toBodilessEntity();
            }

            Files.delete(file);
            log.info("Datei {} importiert ({} Buch/Bücher) und gelöscht", file.getFileName(), books.size());
        } catch (Exception e) {
            log.error("Import von {} fehlgeschlagen, Datei bleibt erhalten", file.getFileName(), e);
        }
    }

    private static List<JsonNode> readArray(JsonNode array) {
        return array.valueStream().toList();
    }
}
