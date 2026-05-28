package com.readify.controller;

import com.readify.dto.BookDto;
import com.readify.model.Book;
import com.readify.model.Role;
import com.readify.model.User;
import com.readify.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final BookService bookService;

    @GetMapping("/")
    public String home(@AuthenticationPrincipal User user) {
        if (user != null && user.getRole() == Role.AUTHOR) {
            return "redirect:/author/dashboard";
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    // ── USER Dashboard ──────────────────────────────────────────
    @GetMapping("/dashboard")
    @Transactional(readOnly = true)
    public String dashboard(@RequestParam(defaultValue = "") String search,
                            @AuthenticationPrincipal User user,
                            Model model) {
        model.addAttribute("books", bookService.searchBooks(search));
        model.addAttribute("search", search);
        model.addAttribute("user", user);
        model.addAttribute("isAuthor", user != null && user.getRole() == Role.AUTHOR);
        return "dashboard";
    }

    // ── AUTHOR Dashboard ─────────────────────────────────────────
    @GetMapping("/author/dashboard")
    @Transactional(readOnly = true)
    public String authorDashboard(@AuthenticationPrincipal User author, Model model) {

        // Guard: if author principal is null, force re-login
        if (author == null) {
            return "redirect:/login";
        }

        List<Book> books = bookService.getBooksByAuthor(author);
        long totalBooks     = books.size();
        long availableBooks = books.stream().filter(Book::isAvailable).count();
        long hiddenBooks    = totalBooks - availableBooks;

        model.addAttribute("books",          books);
        model.addAttribute("totalBooks",     totalBooks);
        model.addAttribute("availableBooks", availableBooks);
        model.addAttribute("hiddenBooks",    hiddenBooks);
        model.addAttribute("user",           author);
        model.addAttribute("bookDto",        new BookDto());
        return "author/dashboard";
    }

    @PostMapping("/author/books/add")
    public String addBook(@Valid @ModelAttribute("bookDto") BookDto dto,
                          BindingResult result,
                          @AuthenticationPrincipal User author,
                          RedirectAttributes redirectAttributes,
                          Model model) {

        if (author == null) return "redirect:/login";

        if (result.hasErrors()) {
            List<Book> books = bookService.getBooksByAuthor(author);
            model.addAttribute("books",          books);
            model.addAttribute("totalBooks",     (long) books.size());
            model.addAttribute("availableBooks", books.stream().filter(Book::isAvailable).count());
            model.addAttribute("hiddenBooks",    books.stream().filter(b -> !b.isAvailable()).count());
            model.addAttribute("user",           author);
            return "author/dashboard";
        }

        try {
            bookService.addBook(dto, author);
            redirectAttributes.addFlashAttribute("successMessage",
                    "\"" + dto.getTitle() + "\" published successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/author/dashboard";
    }

    @PostMapping("/author/books/delete/{id}")
    public String deleteBook(@PathVariable Long id,
                             @AuthenticationPrincipal User author,
                             RedirectAttributes redirectAttributes) {
        if (author == null) return "redirect:/login";
        try {
            bookService.deleteBook(id, author);
            redirectAttributes.addFlashAttribute("successMessage", "Book deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/author/dashboard";
    }

    @PostMapping("/author/books/toggle/{id}")
    public String toggleAvailability(@PathVariable Long id,
                                     @AuthenticationPrincipal User author,
                                     RedirectAttributes redirectAttributes) {
        if (author == null) return "redirect:/login";
        try {
            bookService.toggleAvailability(id, author);
            redirectAttributes.addFlashAttribute("successMessage", "Book availability updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/author/dashboard";
    }
}
