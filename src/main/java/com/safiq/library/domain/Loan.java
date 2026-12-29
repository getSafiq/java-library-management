package com.safiq.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "loans")
public class Loan {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "book_id", nullable = false)
  private Book book;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "member_id", nullable = false)
  private Member member;

  @Column(nullable = false)
  private LocalDate borrowedAt;

  @Column(nullable = false)
  private LocalDate dueAt;

  private LocalDate returnedAt;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private LoanStatus status = LoanStatus.ACTIVE;

  @Column(nullable = false)
  private boolean overdueNotified = false;

  protected Loan() {}

  public Loan(Book book, Member member, LocalDate borrowedAt, LocalDate dueAt) {
    this.book = book;
    this.member = member;
    this.borrowedAt = borrowedAt;
    this.dueAt = dueAt;
  }

  public void markReturned(LocalDate date) {
    this.returnedAt = date;
    this.status = LoanStatus.RETURNED;
  }

  public void markOverdueNotified() {
    this.status = LoanStatus.OVERDUE;
    this.overdueNotified = true;
  }

  public UUID getId() {
    return id;
  }

  public Book getBook() {
    return book;
  }

  public Member getMember() {
    return member;
  }

  public LocalDate getBorrowedAt() {
    return borrowedAt;
  }

  public LocalDate getDueAt() {
    return dueAt;
  }

  public LocalDate getReturnedAt() {
    return returnedAt;
  }

  public LoanStatus getStatus() {
    return status;
  }

  public boolean isOverdueNotified() {
    return overdueNotified;
  }
}
