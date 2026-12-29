package com.safiq.library.web;

import com.safiq.library.domain.Book;
import com.safiq.library.service.LibraryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class LibraryApiController {

  private final LibraryService libraryService;

  public LibraryApiController(LibraryService libraryService) {
    this.libraryService = libraryService;
  }

  @GetMapping("/books")
  public List<Book> searchBooks(
      @RequestParam(required = false) String category, @RequestParam(required = false) String q) {
    return libraryService.searchBooks(category, q);
  }
}
