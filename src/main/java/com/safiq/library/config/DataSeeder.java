package com.safiq.library.config;

import com.safiq.library.domain.Book;
import com.safiq.library.domain.Member;
import com.safiq.library.domain.MemberRole;
import com.safiq.library.repository.BookRepository;
import com.safiq.library.repository.MemberRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.library.seed-demo-data", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

  private final MemberRepository memberRepository;
  private final BookRepository bookRepository;
  private final PasswordEncoder passwordEncoder;

  public DataSeeder(
      MemberRepository memberRepository,
      BookRepository bookRepository,
      PasswordEncoder passwordEncoder) {
    this.memberRepository = memberRepository;
    this.bookRepository = bookRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) {
    if (memberRepository.findByUsername("librarian").isEmpty()) {
      memberRepository.save(
          new Member(
              "librarian",
              "Head Librarian",
              "librarian@library.local",
              passwordEncoder.encode("librarian123"),
              MemberRole.LIBRARIAN));
    }
    if (memberRepository.findByUsername("member").isEmpty()) {
      memberRepository.save(
          new Member(
              "member",
              "Reader Member",
              "member@library.local",
              passwordEncoder.encode("member123"),
              MemberRole.MEMBER));
    }
    if (bookRepository.count() == 0) {
      bookRepository.save(
          new Book(
              "978-0134685991", "Effective Java", "Joshua Bloch", "Software Engineering", 2018, 4));
      bookRepository.save(
          new Book(
              "978-1449373320",
              "Designing Data-Intensive Applications",
              "Martin Kleppmann",
              "Distributed Systems",
              2017,
              3));
      bookRepository.save(
          new Book(
              "978-0132350884", "Clean Code", "Robert C. Martin", "Software Engineering", 2008, 5));
    }
  }
}
