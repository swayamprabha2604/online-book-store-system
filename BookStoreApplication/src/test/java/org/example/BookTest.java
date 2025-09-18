package org.example;

import com.bookstore.model.Book;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void testBookConstructor() {
        Book book = new Book("Java", "Aditya");
        assertEquals("Java", book.getTitle());
    }
}
