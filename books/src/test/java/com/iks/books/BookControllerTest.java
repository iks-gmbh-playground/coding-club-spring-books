package com.iks.books;

import com.iks.books.entity.Book;
import com.iks.books.rest.BookController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class BookControllerTest {

    @Autowired
    private BookController controller;

    @Test
    void savedBookCanBeRetrievedFromDatabase() {
        Book book = new Book();
        book.setTitle("Spring in Action, Sixth Edition");
        book.setAuthor("Craig Walls");
        book.setIsbn("978-1617297571");

        controller.createBook(book);

        Optional<Book> found = controller.findBook(book.getId());

        assertTrue(found.isPresent());
        System.out.println("Gefundenes Buch: " + found.get());
        assertEquals("Spring in Action, Sixth Edition", found.get().getTitle());
    }
}
