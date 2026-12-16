package com.iks.books;

import com.iks.books.entity.Book;
import com.iks.books.repository.BookRepository;
import com.iks.books.rest.BookController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.Optional;

import static com.iks.books.service.BookService.BOOK_CACHE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class BookCacheTest {

    @Autowired
    private BookController controller;

    @MockitoSpyBean
    private BookRepository bookRepository;

    @Autowired
    private CacheManager cacheManager;

    @Test
    void bookIsServedFromCacheWhenLoadedMoreThanOnce() {
        Book book = new Book();
        book.setTitle("Web Caching");
        book.setAuthor("Duane Wessels");
        book.setIsbn("978-1565925366");
        controller.createBook(book);
        var bookId = book.getId();

        Cache cache = cacheManager.getCache(BOOK_CACHE);
        assertNull(cache.get(bookId), "Cache muss vor dem ersten Abruf leer sein");

        // 1. Abruf: geht gegen die Datenbank
        Optional<Book> first = controller.findBook(bookId);
        assertTrue(first.isPresent());
        System.out.println("1. Abruf (Datenbank): " + first.get());
        verify(bookRepository, times(1)).findById(bookId);
        assertNotNull(cache.get(bookId), "Buch muss nach dem ersten Abruf im Cache liegen");

        // 2. Abruf: kommt aus dem Cache, das Repository wird nicht erneut aufgerufen
        Optional<Book> second = controller.findBook(bookId);
        assertTrue(second.isPresent());
        System.out.println("2. Abruf (Cache): " + second.get());
        verify(bookRepository, times(1)).findById(bookId);

        assertEquals(first.get(), second.get());
    }
}
