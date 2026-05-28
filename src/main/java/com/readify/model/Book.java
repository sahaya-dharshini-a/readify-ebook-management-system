package com.readify.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @NotBlank
    @Column(nullable = false)
    private String authorName;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String genre;

    private String language;

    private int pages;

    private String coverImageUrl;

    @Column(nullable = false)
    private String downloadUrl;

    private boolean available;

    @Column(updatable = false)
    private LocalDateTime uploadedAt;

    // FetchType.EAGER prevents LazyInitializationException when
    // Thymeleaf renders book.uploadedBy outside the Hibernate session
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "uploaded_by_id")
    private User uploadedBy;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
        available = true;
    }
}
