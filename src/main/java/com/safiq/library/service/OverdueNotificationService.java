package com.safiq.library.service;

import com.safiq.library.domain.Loan;
import com.safiq.library.domain.LoanStatus;
import com.safiq.library.domain.NotificationLog;
import com.safiq.library.repository.LoanRepository;
import com.safiq.library.repository.NotificationLogRepository;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OverdueNotificationService {

  private static final Logger log = LoggerFactory.getLogger(OverdueNotificationService.class);

  private final LoanRepository loanRepository;
  private final NotificationLogRepository notificationLogRepository;

  public OverdueNotificationService(
      LoanRepository loanRepository, NotificationLogRepository notificationLogRepository) {
    this.loanRepository = loanRepository;
    this.notificationLogRepository = notificationLogRepository;
  }

  @Scheduled(cron = "${app.library.overdue-check-cron:0 0 8 * * *}")
  @Transactional
  public int sendOverdueNotifications() {
    return sendOverdueNotificationsAsOf(LocalDate.now());
  }

  @Transactional
  public int sendOverdueNotificationsAsOf(LocalDate asOf) {
    List<Loan> overdueLoans =
        loanRepository.findUnnotifiedOverdue(List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE), asOf);
    int sent = 0;
    for (Loan loan : overdueLoans) {
      String subject = "Overdue Book Reminder: " + loan.getBook().getTitle();
      String body =
          String.format(
              "Dear %s, your loan for '%s' (ISBN %s) was due on %s. Please return it promptly.",
              loan.getMember().getFullName(),
              loan.getBook().getTitle(),
              loan.getBook().getIsbn(),
              loan.getDueAt());

      notificationLogRepository.save(
          new NotificationLog(loan.getId(), loan.getMember().getEmail(), subject, body));
      loan.markOverdueNotified();
      loanRepository.save(loan);
      log.info(
          "Dispatched overdue notice loanId={} to={}", loan.getId(), loan.getMember().getEmail());
      sent++;
    }
    return sent;
  }
}
