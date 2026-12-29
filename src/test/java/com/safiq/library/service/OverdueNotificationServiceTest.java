package com.safiq.library.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.safiq.library.domain.Book;
import com.safiq.library.domain.Loan;
import com.safiq.library.domain.LoanStatus;
import com.safiq.library.domain.Member;
import com.safiq.library.domain.MemberRole;
import com.safiq.library.repository.BookRepository;
import com.safiq.library.repository.LoanRepository;
import com.safiq.library.repository.MemberRepository;
import com.safiq.library.repository.NotificationLogRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OverdueNotificationServiceTest {

  @Autowired private BookRepository bookRepository;
  @Autowired private MemberRepository memberRepository;
  @Autowired private LoanRepository loanRepository;
  @Autowired private NotificationLogRepository notificationLogRepository;
  @Autowired private OverdueNotificationService overdueNotificationService;

  @Test
  void marksOverdueLoansAndSendsNotificationOnce() {
    Book book =
        bookRepository.save(
            new Book(
                "978-0000000001", "Domain-Driven Design", "Eric Evans", "Architecture", 2003, 2));
    Member member =
        memberRepository.save(
            new Member("reader1", "Alice Reader", "alice@library.test", "hash", MemberRole.MEMBER));
    Loan overdueLoan =
        loanRepository.save(
            new Loan(book, member, LocalDate.now().minusDays(20), LocalDate.now().minusDays(6)));

    int firstPass = overdueNotificationService.sendOverdueNotificationsAsOf(LocalDate.now());
    int secondPass = overdueNotificationService.sendOverdueNotificationsAsOf(LocalDate.now());

    assertThat(firstPass).isEqualTo(1);
    assertThat(secondPass).isZero();
    assertThat(loanRepository.findById(overdueLoan.getId()).orElseThrow().getStatus())
        .isEqualTo(LoanStatus.OVERDUE);
    assertThat(notificationLogRepository.findAllByOrderBySentAtDesc())
        .hasSize(1)
        .first()
        .extracting(n -> n.getRecipientEmail())
        .isEqualTo("alice@library.test");
  }
}
