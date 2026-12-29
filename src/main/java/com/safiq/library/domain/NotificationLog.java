package com.safiq.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_logs")
public class NotificationLog {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false)
  private UUID loanId;

  @Column(nullable = false, length = 180)
  private String recipientEmail;

  @Column(nullable = false, length = 200)
  private String subject;

  @Column(nullable = false, length = 1000)
  private String body;

  @Column(nullable = false, updatable = false)
  private Instant sentAt = Instant.now();

  protected NotificationLog() {}

  public NotificationLog(UUID loanId, String recipientEmail, String subject, String body) {
    this.loanId = loanId;
    this.recipientEmail = recipientEmail;
    this.subject = subject;
    this.body = body;
  }

  public UUID getId() {
    return id;
  }

  public UUID getLoanId() {
    return loanId;
  }

  public String getRecipientEmail() {
    return recipientEmail;
  }

  public String getSubject() {
    return subject;
  }

  public String getBody() {
    return body;
  }

  public Instant getSentAt() {
    return sentAt;
  }
}
