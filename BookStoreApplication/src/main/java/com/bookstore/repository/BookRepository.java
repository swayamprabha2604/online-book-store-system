package com.bookstore.repository;

import com.bookstore.model.Book;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookRepository extends CrudRepository<Book, Long> {

    // 1. Find books by author
    @Query("SELECT b FROM Book b WHERE b.author = :author")
    List<Book> findBooksByAuthor(@Param("author") String author);

    // 2. Find books by price greater than a value
    @Query("SELECT b FROM Book b WHERE b.price > :price")
    List<Book> findBooksCostlierThan(@Param("price") double price);

    @Query(value = "CALL GetBooksByAuthor(:author)", nativeQuery = true)
    List<Book> getBooksByAuthorProcedure(@Param("author") String author);

    @Query("SELECT b FROM Book b JOIN b.category c WHERE c.name = :categoryName")
    List<Book> findBooksByCategoryName(@Param("categoryName") String categoryName);

}
