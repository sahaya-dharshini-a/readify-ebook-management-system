package com.readify.service;

import com.readify.model.Book;
import com.readify.model.User;
import com.readify.model.Role;
import com.readify.repository.BookRepository;
import com.readify.repository.UserRepository;
import com.readify.util.TestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void addBook_Success() {
        User author = TestUtils.createTestUser("author@example.com", Role.AUTHOR);
        when(userRepository.findById(author.getId())).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenReturn(new Book());

        Book result = bookService.addBook(TestUtils.createTestBookDto(), author);

        assertNotNull(result);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void deleteBook_AuthorMismatch_ThrowsException() {
        User requestingUser = TestUtils.createTestUser("wrong@example.com", Role.AUTHOR);
        User bookAuthor = TestUtils.createTestUser("author@example.com", Role.AUTHOR);
        Book book = TestUtils.createTestBook("Book", bookAuthor);
        book.setId(1L);
        requestingUser.setId(2L);
        bookAuthor.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> bookService.deleteBook(1L, requestingUser));
        assertTrue(exception.getMessage().contains("not authorised"));
    }

@Test
    void toggleAvailability_Success() {
        User author = TestUtils.createTestUser("author@example.com", Role.AUTHOR);
        author.setId(1L);
        Book book = TestUtils.createTestBook("Book", author);
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        Book result = bookService.toggleAvailability(1L, author);

        assertNotNull(result);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void getAllAvailableBooks() {
        List<Book> books = List.of(new Book());
        when(bookRepository.findByAvailableTrue()).thenReturn(books);

        List<Book> result = bookService.getAllAvailableBooks();

        assertEquals(1, result.size());
    }

    @Test
    void searchBooks_ReturnsResults() {
        List<Book> books = List.of(new Book());
        when(bookRepository.searchAvailableBooks("test")).thenReturn(books);

        List<Book> result = bookService.searchBooks("test");

        assertEquals(1, result.size());
    }

@Test
    void getBooksByAuthor() {
        User author = TestUtils.createTestUser("author@example.com", Role.AUTHOR);
        author.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        List<Book> books = List.of(new Book());
        when(bookRepository.findByUploadedBy(author)).thenReturn(books);

        List<Book> result = bookService.getBooksByAuthor(author);

        assertEquals(1, result.size());
    }
}

