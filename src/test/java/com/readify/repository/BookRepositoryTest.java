package com.readify.repository;

import com.readify.model.Book;
import com.readify.model.User;
import com.readify.model.Role;
import com.readify.util.TestUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void findByAvailableTrue() {
        User author = TestUtils.createTestUser("author@example.com", Role.AUTHOR);
        author = entityManager.persistFlushFind(author);

        Book book1 = TestUtils.createTestBook("Available Book", author);
        entityManager.persistAndFlush(book1);

        Book book2 = TestUtils.createTestBook("Unavailable Book", author);
        book2.setAvailable(false);
        entityManager.persistAndFlush(book2);

        List<Book> availableBooks = bookRepository.findByAvailableTrue();

        assertEquals(1, availableBooks.size());
        assertTrue(availableBooks.get(0).isAvailable());
    }

    @Test
    void searchAvailableBooks() {
        User author = TestUtils.createTestUser("author@example.com", Role.AUTHOR);
        author = entityManager.persistFlushFind(author);

        Book book = TestUtils.createTestBook("Spring Book", author);
        book.setAvailable(true);
        entityManager.persistAndFlush(book);

        List<Book> results = bookRepository.searchAvailableBooks("Spring");

        assertEquals(1, results.size());
        assertEquals("Spring Book", results.get(0).getTitle());
    }
}

