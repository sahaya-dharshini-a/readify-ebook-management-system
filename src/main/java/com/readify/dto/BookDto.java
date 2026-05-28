package com.readify.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BookDto {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Author name is required")
    private String authorName;

    private String description;
    private String genre;
    private String language;
    private int pages;
    private String coverImageUrl;

    @NotBlank(message = "Download URL is required")
    private String downloadUrl;
}
