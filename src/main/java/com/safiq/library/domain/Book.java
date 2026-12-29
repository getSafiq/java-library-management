package com.safiq.library.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.UUID;

@Entity
@Table(name = "books")
public class Book {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, unique = true, length = 32)
  private String isbn;

  @Column(nullable = false, length = 200)
  private String title;

  @Column(nullable = false, length = 150)
  private String author;

  @Column(nullable = false, length = 80)
  private String category;

  @Column(nullable = false)
  private int publishedYear;

  @Column(nullable = false)
  private int totalCopies;

  @Column(nullable = false)
  private int availableCopies;

  @Version private Long version;

  protected Book() {}

  public Book(
      String isbn,
      String title,
      String author,
      String category,
      int publishedYear,
      int totalCopies) {
    this.isbn = isbn.trim();
    this.title = title.trim();
    this.author = author.trim();
    this.category = category.trim();
    this.publishedYear = publishedYear;
    this.totalCopies = totalCopies;
    this.availableCopies = totalCopies;
  }

  public void checkoutCopy() {
    if (availableCopies <= 0) {
      throw new IllegalStateException("No copies available for book: " + title);
    }
    this.availableCopies--;
  }

  public void returnCopy() {
    if (availableCopies < totalCopies) {
      this.availableCopies++;
    }
  }

  public UUID getId() {
    return id;
  }

  public String getIsbn() {
    return isbn;
  }

  public String getTitle() {
    return title;
  }

  public String getAuthor() {
    return author;
  }

  public String getCategory() {
    return category;
  }

  public int getPublishedYear() {
    return publishedYear;
  }

  public int getTotalCopies() {
    return totalCopies;
  }

  public int getAvailableCopies() {
    return availableCopies;
  }
}
