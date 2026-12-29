package com.safiq.library.service;

import com.safiq.library.domain.Book;
import com.safiq.library.domain.Loan;
import com.safiq.library.domain.LoanStatus;
import com.safiq.library.domain.Member;
import com.safiq.library.repository.BookRepository;
import com.safiq.library.repository.LoanRepository;
import com.safiq.library.repository.MemberRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LibraryService {

  private static final Logger log = LoggerFactory.getLogger(LibraryService.class);

  private final BookRepository bookRepository;
  private final MemberRepository memberRepository;
  private final LoanRepository loanRepository;
  private final int defaultLoanDays;

  public LibraryService(
      BookRepository bookRepository,
      MemberRepository memberRepository,
      LoanRepository loanRepository,
      @Value("${app.library.default-loan-days:14}") int defaultLoanDays) {
    this.bookRepository = bookRepository;
    this.memberRepository = memberRepository;
    this.loanRepository = loanRepository;
    this.defaultLoanDays = defaultLoanDays;
  }

  @Transactional(readOnly = true)
  public List<Book> searchBooks(String category, String query) {
    String cat = (category == null || category.isBlank()) ? null : category.trim();
    String q = (query == null || query.isBlank()) ? null : query.trim();
    return bookRepository.search(cat, q);
  }

  @Transactional
  public Book addBook(
      String isbn, String title, String author, String category, int publishedYear, int copies) {
    if (bookRepository.existsByIsbn(isbn.trim())) {
      throw new IllegalArgumentException("Book with ISBN already exists: " + isbn);
    }
    return bookRepository.save(new Book(isbn, title, author, category, publishedYear, copies));
  }

  @Transactional
  public Loan borrowBook(UUID bookId, String username) {
    Book book =
        bookRepository
            .findById(bookId)
            .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));
    Member member =
        memberRepository
            .findByUsername(username.toLowerCase())
            .orElseThrow(() -> new IllegalArgumentException("Member not found: " + username));
    book.checkoutCopy();
    bookRepository.save(book);
    LocalDate today = LocalDate.now();
    Loan loan = loanRepository.save(new Loan(book, member, today, today.plusDays(defaultLoanDays)));
    log.info("Loan created id={} book={} member={}", loan.getId(), book.getIsbn(), username);
    return loan;
  }

  @Transactional
  public Loan returnBook(UUID loanId, String username, boolean isStaff) {
    Loan loan =
        loanRepository
            .findById(loanId)
            .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanId));
    if (!isStaff && !loan.getMember().getUsername().equalsIgnoreCase(username)) {
      throw new IllegalArgumentException("Cannot return another member's loan");
    }
    if (loan.getStatus() == LoanStatus.RETURNED) {
      return loan;
    }
    loan.markReturned(LocalDate.now());
    Book book = loan.getBook();
    book.returnCopy();
    bookRepository.save(book);
    log.info("Loan returned id={} book={}", loan.getId(), book.getIsbn());
    return loanRepository.save(loan);
  }

  @Transactional(readOnly = true)
  public List<Loan> getMemberLoans(String username) {
    return loanRepository.findByMemberUsernameOrderByBorrowedAtDesc(username.toLowerCase());
  }
}
