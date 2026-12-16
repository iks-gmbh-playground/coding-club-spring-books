package com.iks.books.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

/**
 * Book entity.
 */
@Entity
@Table(name = "BOOK",
        indexes = {
                @Index(name = "BOOK_PK",
                        columnList = "id", unique = true),
                @Index(name = "BOOK_UX_TITLE_AUTHOR",
                        columnList = "title, author"),
                @Index(name = "BOOK_UX_AUTHOR_TITLE",
                        columnList = "author, title"),
                @Index(name = "BOOK_UX_ISBN",
                        columnList = "isbn", unique = true)
        } )
@Getter
@Setter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class Book {

    /** Book ID */
    @Id
    @GeneratedValue
    @EqualsAndHashCode.Include
    @Schema(description = "Book ID")
    Long id;

    /** Book title */
    @Column(nullable = false, length = 100)
    @Schema(description = "Book title", example = "Java ist auch eine Insel")
    String title;

    /** Author name */
    @Column(length = 100)
    @Schema(description = "Author name(s)", example = "Christian Ullenboom")
    String author;

    /** ISBN number */
    @Column(length = 17)
    @Schema(description = "ISBN number", example = "978-3-367-11134-3")
    String isbn;
}
