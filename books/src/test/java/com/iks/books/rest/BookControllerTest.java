package com.iks.books.rest;

import com.iks.books.entity.Book;
import com.iks.books.service.BookService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @MockitoBean
    private BookService service;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createBookReturnsOkAndDelegatesToService() throws Exception {
        mockMvc.perform(post("/book")
                        .contentType("application/json")
                        .content("""
                                {"title": "Dune", "author": "Frank Herbert", "isbn": "9780441013593"}
                                """))
                .andExpect(status().isOk());

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(service).addBook(captor.capture());
        Book saved = captor.getValue();
        assertThat(saved.getTitle()).isEqualTo("Dune");
        assertThat(saved.getAuthor()).isEqualTo("Frank Herbert");
        assertThat(saved.getIsbn()).isEqualTo("9780441013593");
    }

    @Test
    void listBooksReturnsAllBooks() throws Exception {
        Book dune = new Book();
        dune.setId(1L);
        dune.setTitle("Dune");
        dune.setAuthor("Frank Herbert");
        dune.setIsbn("9780441013593");

        Book hobbit = new Book();
        hobbit.setId(2L);
        hobbit.setTitle("The Hobbit");
        hobbit.setAuthor("J.R.R. Tolkien");
        hobbit.setIsbn("9780547928227");

        when(service.getAllBooks()).thenReturn(List.of(dune, hobbit));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Dune"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("The Hobbit"));
    }

    @Test
    void findBookReturnsBookById() throws Exception {
        Book dune = new Book();
        dune.setId(1L);
        dune.setTitle("Dune");
        dune.setAuthor("Frank Herbert");
        dune.setIsbn("9780441013593");

        when(service.getBook(1L)).thenReturn(Optional.of(dune));

        mockMvc.perform(get("/book/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Dune"))
                .andExpect(jsonPath("$.author").value("Frank Herbert"))
                .andExpect(jsonPath("$.isbn").value("9780441013593"));
    }

    @Test
    void deleteBookReturnsNoContentWhenBookExists() throws Exception {
        when(service.deleteBook(1L)).thenReturn(true);

        mockMvc.perform(delete("/book/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(service).deleteBook(1L);
    }
}
