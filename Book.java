package com.mycompany.librarybookmanagement;

import java.time.LocalDate;

public class Book {
    private final String id;
    private final String title;
    private final String author;
    private boolean available;
    private String borrowedById;
    private String borrowedByName;
    private LocalDate dueDate;

    public Book(String id, String title, String author, boolean available) {
        this.id = id.trim();
        this.title = title.trim();
        this.author = author.trim();
        this.available = available;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getBorrowedById() {
        return borrowedById;
    }

    public String getBorrowedByName() {
        return borrowedByName;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void borrowTo(String memberId, String memberName, LocalDate dueDate) {
        this.available = false;
        this.borrowedById = memberId.trim();
        this.borrowedByName = memberName.trim();
        this.dueDate = dueDate;
    }

    public void returnBook() {
        this.available = true;
        this.borrowedById = null;
        this.borrowedByName = null;
        this.dueDate = null;
    }

    @Override
    public String toString() {
        if (available) {
            return String.format("[%s] \"%s\" by %s — Available", id, title, author);
        }
        return String.format("[%s] \"%s\" by %s — Checked Out to %s (%s), due %s",
                id, title, author, borrowedByName, borrowedById, dueDate);
    }
}