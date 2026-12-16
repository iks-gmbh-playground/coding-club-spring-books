package com.iks.books.rest;

import com.iks.books.entity.Book;
import com.iks.books.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class BookController {

    @Autowired
    private BookService service;

    @GetMapping("/books")
    public List<Book> listBooks() {
        return service.getAllBooks();
    }

    @PostMapping("/book")
    public void createBook(@RequestBody Book book) {
        service.addBook(book);
    }

    @GetMapping("/book/{id}")
    public Optional<Book> findBook(@PathVariable long id) {
        return service.getBook(id);
    }

    @DeleteMapping("/book/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable long id) {
        if (service.deleteBook(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
