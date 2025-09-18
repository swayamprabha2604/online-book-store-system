package com.bookstore.service;

import com.bookstore.model.Book;
import java.util.List;

public interface BookService {
    List<Book> getAllBooks();
    Book getBookById(Long id);
    void saveBook(Book book);
    void deleteBookById(Long id);

    // Add new methods
    List<Book> getBooksByAuthor(String author);
    List<Book> getExpensiveBooks(double price);
    void saveBooksBatch(List<Book> books);
}
