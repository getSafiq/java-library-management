package com.safiq.library.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.safiq.library.domain.Book;
import com.safiq.library.domain.Member;
import com.safiq.library.domain.MemberRole;
import com.safiq.library.repository.BookRepository;
import com.safiq.library.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LibraryWebIntegrationTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private BookRepository bookRepository;
  @Autowired private MemberRepository memberRepository;

  @Test
  void publicCatalogDisplaysSearchResults() throws Exception {
    bookRepository.save(
        new Book("978-1111111111", "Java Concurrency in Practice", "Brian Goetz", "Java", 2006, 3));

    mockMvc
        .perform(get("/books").param("q", "Concurrency"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Java Concurrency in Practice")));
  }

  @Test
  @WithMockUser(username = "borrower", roles = "MEMBER")
  void memberCannotAccessAdminBooksPage() throws Exception {
    mockMvc.perform(get("/admin/books")).andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(username = "staff", roles = "LIBRARIAN")
  void librarianCanAddBook() throws Exception {
    mockMvc
        .perform(
            post("/admin/books")
                .with(csrf())
                .param("isbn", "978-2222222222")
                .param("title", "Spring in Action")
                .param("author", "Craig Walls")
                .param("category", "Spring")
                .param("publishedYear", "2022")
                .param("totalCopies", "4"))
        .andExpect(status().is3xxRedirection());

    assertThat(bookRepository.existsByIsbn("978-2222222222")).isTrue();
  }

  @Test
  @WithMockUser(username = "borrower2", roles = "MEMBER")
  void memberCanBorrowBookAndDecrementAvailability() throws Exception {
    memberRepository.save(
        new Member("borrower2", "Bob Reader", "bob@library.test", "hash", MemberRole.MEMBER));
    Book book =
        bookRepository.save(
            new Book("978-3333333333", "Refactoring", "Martin Fowler", "Software", 2018, 2));

    mockMvc
        .perform(post("/books/" + book.getId() + "/borrow").with(csrf()))
        .andExpect(status().is3xxRedirection());

    assertThat(bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies())
        .isEqualTo(1);
  }
}
