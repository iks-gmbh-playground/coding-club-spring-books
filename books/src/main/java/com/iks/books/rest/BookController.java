package com.iks.books.rest;

import com.iks.books.entity.Book;
import com.iks.books.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.JDBCConnectionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;

import java.sql.SQLException;
import java.util.List;

@Slf4j
@RestController
@ApiResponses(value = {
        @ApiResponse(responseCode = "401", description = "Unauthorized access error"),
        @ApiResponse(responseCode = "403", description = "Forbidden access error"),
        @ApiResponse(responseCode = "500", description = "Internal server error"),
        @ApiResponse(responseCode = "503", description = "Service unavailable")
})
public class BookController {

    @Autowired
    private BookService service;


    @Operation(summary = "Get list of books.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Books found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = Book.class))))
    })
    @GetMapping("/books")
    public List<Book> listBooks() {
        return service.getAllBooks();
    }


    @Operation(summary = "Get book of given ID.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Book found",
                    content = @Content(schema = @Schema(implementation = Book.class))),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @GetMapping("/book/{id}")
    public ResponseEntity<Book> findBook(@PathVariable long id) {
        return service.getBook(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }


    @Operation(summary = "Create book.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Book created"),
            @ApiResponse(responseCode = "409", description = "Book already exists"),
            @ApiResponse(responseCode = "400", description = "Book data not valid")
    })
    @PostMapping("/book")
    public ResponseEntity<Long> createBook(@RequestBody Book book) {
        try {
            return ResponseEntity.ok().body(service.addBook(book));
        } catch (DuplicateKeyException e) {
            log.error("Book already exists: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (DataIntegrityViolationException e) {
            log.error("Error while creating book: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }


    @Operation(summary = "Delete book of given ID.",
            security = @SecurityRequirement(name = "basicAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @DeleteMapping("/book/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable long id) {
        if (service.deleteBook(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }


    @ExceptionHandler(value = {JDBCConnectionException.class, TransactionException.class, SQLException.class})
    @ResponseStatus(code = HttpStatus.SERVICE_UNAVAILABLE, reason = "Database is not available, retry later again.")
    public void handlePersistenceException(Exception e) {
    }

    @ExceptionHandler(value = {ResourceAccessException.class})
    @ResponseStatus(code = HttpStatus.SERVICE_UNAVAILABLE, reason = "Service is not available, retry later again.")
    public void handleResourceAccessException(Exception e) {
    }
}
