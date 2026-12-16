package com.iks.books.service;

import com.iks.books.entity.Book;
import com.iks.books.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public Long addBook(Book book) {
        bookRepository.save(book);
        return book.getId();
    }

    public Optional<Book> getBook(long id) {
        return bookRepository.findById(id);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * Deletes the book with the given id.
     *
     * @return {@code true} if a book was deleted, {@code false} if no book has that id
     */
    public boolean deleteBook(long id) {
        if (!bookRepository.existsById(id)) {
            return false;
        }
        bookRepository.deleteById(id);
        return true;
    }
}
