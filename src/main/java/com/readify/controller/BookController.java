package com.readify.controller;

import com.readify.dto.BookDto;
import com.readify.model.Book;
import com.readify.model.User;
import com.readify.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllAvailableBooks());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchBooks(@RequestParam(defaultValue = "") String query) {
        return ResponseEntity.ok(bookService.searchBooks(query));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getBook(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<Book> addBook(@Valid @RequestBody BookDto dto,
                                        @AuthenticationPrincipal User author) {
        return ResponseEntity.ok(bookService.addBook(dto, author));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<String> deleteBook(@PathVariable Long id,
                                             @AuthenticationPrincipal User author) {
        bookService.deleteBook(id, author);
        return ResponseEntity.ok("Book deleted.");
    }

    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<Book> toggle(@PathVariable Long id,
                                       @AuthenticationPrincipal User author) {
        return ResponseEntity.ok(bookService.toggleAvailability(id, author));
    }

    @GetMapping("/my-books")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<List<Book>> myBooks(@AuthenticationPrincipal User author) {
        return ResponseEntity.ok(bookService.getBooksByAuthor(author));
    }
}
