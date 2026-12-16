package com.iks.books.job;

import com.iks.books.entity.Book;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;

class BookImportJobTest {

    @TempDir
    Path importDir;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final List<String> receivedBodies = new CopyOnWriteArrayList<>();
    private HttpServer server;
    private BookImportJob job;

    @BeforeEach
    void startServerAndJob() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/book", exchange -> {
            receivedBodies.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        server.start();

        String url = "http://localhost:" + server.getAddress().getPort() + "/book";
        job = new BookImportJob(importDir.toString(), url, objectMapper);
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void importsSingleBookFromJsonFileAndDeletesFile() throws IOException {
        Path file = writeFile("dune.json", """
                {"title": "Dune", "author": "Frank Herbert", "isbn": "9780441013593"}
                """);

        job.importBooks();

        assertThat(receivedBodies).hasSize(1);
        Book sent = objectMapper.readValue(receivedBodies.get(0), Book.class);
        assertThat(sent.getTitle()).isEqualTo("Dune");
        assertThat(sent.getAuthor()).isEqualTo("Frank Herbert");
        assertThat(sent.getIsbn()).isEqualTo("9780441013593");
        assertThat(file).doesNotExist();
    }

    @Test
    void importsEveryBookFromJsonArrayAndDeletesFile() throws IOException {
        Path file = writeFile("library.json", """
                [
                  {"title": "Dune", "author": "Frank Herbert", "isbn": "9780441013593"},
                  {"title": "The Hobbit", "author": "J.R.R. Tolkien", "isbn": "9780547928227"}
                ]
                """);

        job.importBooks();

        assertThat(receivedBodies).hasSize(2);
        assertThat(objectMapper.readValue(receivedBodies.get(0), Book.class).getTitle()).isEqualTo("Dune");
        assertThat(objectMapper.readValue(receivedBodies.get(1), Book.class).getTitle()).isEqualTo("The Hobbit");
        assertThat(file).doesNotExist();
    }

    @Test
    void ignoresFilesWithoutJsonExtension() throws IOException {
        Path notes = writeFile("notes.txt", "kein Buch");

        job.importBooks();

        assertThat(receivedBodies).isEmpty();
        assertThat(notes).exists();
    }

    @Test
    void keepsFileWhenBackendRejectsBook() throws IOException {
        server.removeContext("/book");
        server.createContext("/book", exchange -> {
            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        });
        Path file = writeFile("dune.json", """
                {"title": "Dune", "author": "Frank Herbert", "isbn": "9780441013593"}
                """);

        job.importBooks();

        assertThat(file).exists();
    }

    private Path writeFile(String name, String content) throws IOException {
        return Files.writeString(importDir.resolve(name), content, StandardCharsets.UTF_8);
    }
}
