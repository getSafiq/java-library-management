package com.safiq.library.web;

import com.safiq.library.domain.LoanStatus;
import com.safiq.library.repository.LoanRepository;
import com.safiq.library.repository.NotificationLogRepository;
import com.safiq.library.service.LibraryService;
import com.safiq.library.service.OverdueNotificationService;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LibraryWebController {

  private final LibraryService libraryService;
  private final OverdueNotificationService overdueService;
  private final LoanRepository loanRepository;
  private final NotificationLogRepository notificationLogRepository;

  public LibraryWebController(
      LibraryService libraryService,
      OverdueNotificationService overdueService,
      LoanRepository loanRepository,
      NotificationLogRepository notificationLogRepository) {
    this.libraryService = libraryService;
    this.overdueService = overdueService;
    this.loanRepository = loanRepository;
    this.notificationLogRepository = notificationLogRepository;
  }

  @GetMapping({"/", "/books"})
  public String catalog(
      @RequestParam(required = false) String category,
      @RequestParam(required = false) String q,
      Model model) {
    model.addAttribute("books", libraryService.searchBooks(category, q));
    model.addAttribute("category", category);
    model.addAttribute("q", q);
    return "catalog";
  }

  @GetMapping("/login")
  public String login() {
    return "login";
  }

  @PostMapping("/books/{id}/borrow")
  public String borrowBook(
      @PathVariable UUID id, Authentication auth, RedirectAttributes redirectAttributes) {
    try {
      libraryService.borrowBook(id, auth.getName());
      redirectAttributes.addFlashAttribute("message", "Book borrowed successfully.");
    } catch (RuntimeException ex) {
      redirectAttributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/books";
  }

  @GetMapping("/my-loans")
  public String myLoans(Authentication auth, Model model) {
    model.addAttribute("loans", libraryService.getMemberLoans(auth.getName()));
    return "my-loans";
  }

  @PostMapping("/loans/{id}/return")
  public String returnBook(
      @PathVariable UUID id, Authentication auth, RedirectAttributes redirectAttributes) {
    boolean isStaff =
        auth.getAuthorities().stream()
            .anyMatch(
                a ->
                    a.getAuthority().equals("ROLE_LIBRARIAN")
                        || a.getAuthority().equals("ROLE_ADMIN"));
    libraryService.returnBook(id, auth.getName(), isStaff);
    redirectAttributes.addFlashAttribute("message", "Book returned.");
    return "redirect:/my-loans";
  }

  @GetMapping("/admin/books")
  public String adminBooks(Model model) {
    model.addAttribute("books", libraryService.searchBooks(null, null));
    return "admin-books";
  }

  @PostMapping("/admin/books")
  public String createBook(
      @RequestParam String isbn,
      @RequestParam String title,
      @RequestParam String author,
      @RequestParam String category,
      @RequestParam int publishedYear,
      @RequestParam int totalCopies,
      RedirectAttributes redirectAttributes) {
    try {
      libraryService.addBook(isbn, title, author, category, publishedYear, totalCopies);
      redirectAttributes.addFlashAttribute("message", "Added book: " + title);
    } catch (RuntimeException ex) {
      redirectAttributes.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/admin/books";
  }

  @GetMapping("/admin/overdue")
  public String adminOverdue(Model model) {
    model.addAttribute(
        "overdueLoans", loanRepository.findByStatusOrderByDueAtAsc(LoanStatus.OVERDUE));
    model.addAttribute("notifications", notificationLogRepository.findAllByOrderBySentAtDesc());
    return "admin-overdue";
  }

  @PostMapping("/admin/overdue/notify")
  public String triggerOverdueNotifications(RedirectAttributes redirectAttributes) {
    int count = overdueService.sendOverdueNotifications();
    redirectAttributes.addFlashAttribute("message", "Sent " + count + " overdue notification(s).");
    return "redirect:/admin/overdue";
  }
}
