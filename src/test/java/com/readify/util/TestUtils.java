package com.readify.util;

import com.readify.dto.AuthDto;
import com.readify.dto.BookDto;
import com.readify.model.Book;
import com.readify.model.Role;
import com.readify.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class TestUtils {

public static User createTestUser(String email, Role role) {
        User user = User.builder()
            .fullName("Test User")
            .email(email)
            .password("testpassword")
            .role(role)
            .build();
        return user;
    }

public static Book createTestBook(String title, User author) {
        Book book = Book.builder()
            .title(title)
            .authorName("Test Author")
            .description("Test Description")
            .genre("Fiction")
            .language("English")
            .pages(100)
            .coverImageUrl("test-cover.jpg")
            .downloadUrl("test-download.pdf")
            .available(true)
            .uploadedBy(author)
            .build();
        return book;
    }

    public static BookDto createTestBookDto() {
        BookDto dto = new BookDto();
        dto.setTitle("Test Book");
        dto.setAuthorName("Test Author");
        dto.setDescription("Test Description");
        dto.setGenre("Fiction");
        dto.setLanguage("English");
        dto.setPages(100);
        dto.setCoverImageUrl("test-cover.jpg");
        dto.setDownloadUrl("test-download.pdf");
        return dto;
    }

    public static AuthDto.RegisterRequest createRegisterRequest(String email, Role role) {
        AuthDto.RegisterRequest request = new AuthDto.RegisterRequest();
        request.setFullName("Test User");
        request.setEmail(email);
        request.setPassword("password123");
        request.setRole(role);
        return request;
    }

    public static AuthDto.LoginRequest createLoginRequest(String email) {
        AuthDto.LoginRequest request = new AuthDto.LoginRequest();
        request.setEmail(email);
        request.setPassword("password123");
        return request;
    }

    public static String asJsonString(Object obj) {
        try {
            return new ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
