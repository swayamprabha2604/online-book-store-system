package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookServiceImpl.class);

    @Autowired
    private BookRepository bookRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void saveBooksBatch(List<Book> books) {
        int batchSize = 30; // match with your properties
        for (int i = 0; i < books.size(); i++) {
            entityManager.persist(books.get(i));
            if (i > 0 && i % batchSize == 0) {
                entityManager.flush();
                entityManager.clear();
            }
        }
        entityManager.flush();
        entityManager.clear();
    }

    @Override
    @Cacheable("books")
    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        logger.info("Fetching all books from the database");
        return (List<Book>) bookRepository.findAll();
    }

    @Override
    @Cacheable("books")
    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    @Override
    @CacheEvict(value = "books", allEntries = true)
    @Transactional
    public void saveBook(Book book) {
        Book toSave;

        if (book.getId() != null) {
            // Fetch existing from DB
            Book existing = bookRepository.findById(book.getId())
                    .orElseThrow(() -> new RuntimeException("Book not found"));

            // Copy all editable fields
            existing.setTitle(book.getTitle());
            existing.setAuthor(book.getAuthor());
            existing.setCategory(book.getCategory());
            existing.setPrice(book.getPrice());

            // If using @Version, make sure it's mapped correctly by Hibernate (no need to set manually)
            toSave = existing;
        } else {
            toSave = book;
        }

        // Save final object
        bookRepository.save(toSave);

        // Now crash simulation uses final object
        if (toSave.getTitle().equalsIgnoreCase("Crash")) {
            throw new RuntimeException("Simulated error: rollback should occur!");
        }
    }



    @Override
    @CacheEvict(value = "books", allEntries = true)
    @Transactional
    public void deleteBookById(Long id) {
        logger.warn("Deleting book with ID: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        bookRepository.delete(book); // safer with @Version
    }


    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooksByAuthor(String author) {
        return (List<Book>) bookRepository.findBooksByAuthor(author); // JPQL method
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getExpensiveBooks(double price) {
        return bookRepository.findBooksCostlierThan(price); // JPQL method
    }
}
