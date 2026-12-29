package com.safiq.library.repository;

import com.safiq.library.domain.Loan;
import com.safiq.library.domain.LoanStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<Loan, UUID> {
  List<Loan> findByMemberUsernameOrderByBorrowedAtDesc(String username);

  @Query(
      """
      SELECT l FROM Loan l
      WHERE l.status IN :statuses
        AND l.dueAt < :asOf
        AND l.overdueNotified = false
      """)
  List<Loan> findUnnotifiedOverdue(
      @Param("statuses") List<LoanStatus> statuses, @Param("asOf") LocalDate asOf);

  List<Loan> findByStatusOrderByDueAtAsc(LoanStatus status);
}
