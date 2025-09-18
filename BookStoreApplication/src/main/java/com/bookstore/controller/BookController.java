package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.model.BookListWrapper;
import com.bookstore.model.Category;
import com.bookstore.repository.CategoryRepository;
import com.bookstore.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
public class BookController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BookService bookService;

    @GetMapping("/")
    public String viewHomePage(Model model) {
        List<Book> books = bookService.getAllBooks();


        System.out.println("Books from DB:");
        books.forEach(book -> System.out.println(book.getTitle()));

        model.addAttribute("listBooks", books); // ✅ Make sure this is set correctly
        return "index";
    }

    @GetMapping("/books/available")
    public String viewAvailableBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());  // Or use a custom method like getAvailableBooks()
        return "available_books"; // This will be the name of your HTML file
    }

    @GetMapping("/showNewBookForm")
    public String showNewBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryRepository.findAll()); // ✅ add this
        return "new_book";
    }

    @PostMapping("/saveBook")
    public String saveBook(@ModelAttribute("book") Book book) {
        bookService.saveBook(book);  // This is important
        return "redirect:/";
    }

    @GetMapping("/showFormForUpdate/{id}")
    public String showFormForUpdate(@PathVariable(value = "id") long id, Model model) {
        Book book = bookService.getBookById(id);
        model.addAttribute("book", book);
        model.addAttribute("categories", categoryRepository.findAll()); // ✅ add this
        return "update_book";
    }
    @GetMapping("/deleteBook/{id}")
    public String deleteBook(@PathVariable(value = "id") long id) {
        bookService.deleteBookById(id);
        return "redirect:/";
    }

    @GetMapping("/books/author")
    public String getBooksByAuthor(@RequestParam String author, Model model) {
        List<Book> books = bookService.getBooksByAuthor(author);
        model.addAttribute("books", books);
        return "book_list";  // reuse your existing book list template
    }

    @GetMapping("/books/expensive")
    public String getExpensiveBooks(@RequestParam double price, Model model) {
        List<Book> books = bookService.getExpensiveBooks(price);
        model.addAttribute("books", books);
        return "book_list";
    }

    @PostMapping("/batch")
    @ResponseBody
    public String addBooksInBatch() {
        List<Book> books = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            books.add(new Book("Book " + i, "Author " + i));
        }
        bookService.saveBooksBatch(books);
        return "Batch Insert Completed!";
    }

    @PostMapping("/books/batchUploadManual")
    public String saveManualBooks(
            @RequestParam List<String> titles,
            @RequestParam List<String> authors,
            @RequestParam List<Double> prices,
            @RequestParam List<String> categories) {

        List<Book> books = new ArrayList<>();

        for (int i = 0; i < titles.size(); i++) {
            Book book = new Book();
            book.setTitle(titles.get(i));
            book.setAuthor(authors.get(i));
            book.setPrice(prices.get(i));

            // ✅ Check if category already exists in DB
            String categoryName = categories.get(i);
            Category category = categoryRepository.findByName(categoryName);

            if (category == null) {
                category = new Category();
                category.setName(categoryName);
                category = categoryRepository.save(category);  // ✅ Save it first
            }

            book.setCategory(category);
            books.add(book);
        }
        System.out.println("Books to save:");
        for (Book b : books) {
            System.out.println(b.getTitle() + " - " + b.getAuthor() + " - ₹" + b.getPrice());
        }


        bookService.saveBooksBatch(books);
        return "redirect:/";
    }


    @GetMapping("/books/audit")
    public String showAuditLogs(Model model) {
        List<Book> books = bookService.getAllBooks();
        model.addAttribute("books", books);
        return "audit"; // refers to audit.html
    }

    @PostMapping("/saveBooksBatch")
    public String saveBooksBatch(@ModelAttribute BookListWrapper booksWrapper) {
        bookService.saveBooksBatch(booksWrapper.getBooks());
        return "redirect:/";
    }

}
