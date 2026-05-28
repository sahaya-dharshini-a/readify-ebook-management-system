package com.readify.service;

import com.readify.dto.BookDto;
import com.readify.model.Book;
import com.readify.model.User;
import com.readify.repository.BookRepository;
import com.readify.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Transactional
    public Book addBook(BookDto dto, User author) {
        // Reload user from DB by ID to get a fully managed entity
        User managedAuthor = userRepository.findById(author.getId())
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + author.getId()));

        Book book = Book.builder()
                .title(dto.getTitle())
                .authorName(dto.getAuthorName())
                .description(dto.getDescription())
                .genre(dto.getGenre())
                .language(dto.getLanguage())
                .pages(dto.getPages())
                .coverImageUrl(dto.getCoverImageUrl())
                .downloadUrl(dto.getDownloadUrl())
                .available(true)
                .uploadedBy(managedAuthor)
                .build();
        return bookRepository.save(book);
    }

    @Transactional
    public void deleteBook(Long bookId, User requestingUser) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found: " + bookId));
        if (!book.getUploadedBy().getId().equals(requestingUser.getId())) {
            throw new RuntimeException("You are not authorised to delete this book.");
        }
        bookRepository.delete(book);
    }

    @Transactional
    public Book toggleAvailability(Long bookId, User requestingUser) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found: " + bookId));
        if (!book.getUploadedBy().getId().equals(requestingUser.getId())) {
            throw new RuntimeException("Not authorised.");
        }
        book.setAvailable(!book.isAvailable());
        return bookRepository.save(book);
    }

    @Transactional(readOnly = true)
    public List<Book> searchBooks(String query) {
        if (query == null || query.isBlank()) {
            return bookRepository.findByAvailableTrue();
        }
        return bookRepository.searchAvailableBooks(query.trim());
    }

    @Transactional(readOnly = true)
    public List<Book> getAllAvailableBooks() {
        return bookRepository.findByAvailableTrue();
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByAuthor(User author) {
        // Use ID-based lookup — most reliable with Spring Security principal
        User managedAuthor = userRepository.findById(author.getId())
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + author.getId()));
        return bookRepository.findByUploadedBy(managedAuthor);
    }

    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found: " + id));
    }
}
