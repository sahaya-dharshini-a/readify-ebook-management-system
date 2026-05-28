package com.readify.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.readify.model.Book;
import com.readify.model.Role;
import com.readify.model.User;
import com.readify.service.BookService;
import com.readify.util.TestUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private com.readify.security.JwtUtil jwtUtil;

    @MockBean
    private com.readify.security.CustomUserDetailsService userDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllBooks() throws Exception {
        // Given
        User author1 = TestUtils.createTestUser("author@example.com", Role.AUTHOR);
        author1.setId(1L);
        Book book1 = TestUtils.createTestBook("Book 1", author1);
        List<Book> books = List.of(book1);
        when(bookService.getAllAvailableBooks()).thenReturn(books);

        // When & Then
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Book 1"));
    }

    @Test
    void searchBooks() throws Exception {
        // Given
    User testUser = TestUtils.createTestUser("test@example.com", Role.AUTHOR);
    testUser.setId(1L);
    List<Book> books = List.of(TestUtils.createTestBook("Test Book", testUser));
        when(bookService.searchBooks("test")).thenReturn(books);

        // When & Then
        mockMvc.perform(get("/api/books")
                        .param("query", "test"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "AUTHOR")
    void addBook_Authorized() throws Exception {
        // Given
        User author2 = TestUtils.createTestUser("author@example.com", Role.AUTHOR);
        author2.setId(1L);
        Book book = TestUtils.createTestBook("New Book", author2);
        when(bookService.addBook(any(), any(User.class))).thenReturn(book);

        // When & Then
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestUtils.asJsonString(TestUtils.createTestBookDto())))
                .andExpect(status().isOk());
    }

    @Test
    void addBook_Unauthorized() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }
}

