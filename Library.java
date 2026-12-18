package com.mycompany.librarybookmanagement;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Library {

    public static class Member {
        private final String id;
        private final String name;
        private final String pin;

        public Member(String id, String name, String pin) {
            this.id = id.trim().toUpperCase();
            this.name = name.trim();
            this.pin = pin.trim();
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public boolean verifyPin(String candidatePin) {
            return candidatePin != null && pin.equals(candidatePin.trim());
        }
    }

    private final List<Book> books = new ArrayList<>();
    private final Map<String, Member> members = new LinkedHashMap<>();

    public boolean registerMember(String id, String name, String pin) {
        if (id == null || id.isBlank() || name == null || name.isBlank() || pin == null || pin.isBlank()) {
            return false;
        }
        String normalizedId = id.trim().toUpperCase();
        String cleanPin = pin.trim();
        if (cleanPin.length() < 4 || members.containsKey(normalizedId)) {
            return false;
        }
        members.put(normalizedId, new Member(normalizedId, name, cleanPin));
        return true;
    }

    public Member authenticateMember(String memberId, String pin) {
        if (memberId == null || memberId.isBlank()) {
            return null;
        }
        Member m = members.get(memberId.trim().toUpperCase());
        if (m != null && m.verifyPin(pin)) {
            return m;
        }
        return null;
    }

    public List<Member> getAllMembers() {
        return new ArrayList<>(members.values());
    }

    public Book findBookById(String bookId) {
        if (bookId == null) {
            return null;
        }
        for (Book b : books) {
            if (b.getId().equalsIgnoreCase(bookId.trim())) {
                return b;
            }
        }
        return null;
    }

    public boolean addBook(String id, String title, String author) {
        if (id == null || id.isBlank() || title == null || title.isBlank() || author == null || author.isBlank()) {
            return false;
        }
        if (findBookById(id) != null) {
            return false;
        }
        books.add(new Book(id, title, author, true));
        return true;
    }

    public boolean removeBook(String id) {
        Book b = findBookById(id);
        if (b == null) {
            return false;
        }
        return books.remove(b);
    }

    public List<Book> searchBooks(String query) {
        List<Book> matches = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return matches;
        }
        String needle = query.trim().toLowerCase();
        for (Book b : books) {
            if (b.getId().toLowerCase().contains(needle)
                    || b.getTitle().toLowerCase().contains(needle)
                    || b.getAuthor().toLowerCase().contains(needle)) {
                matches.add(b);
            }
        }
        return matches;
    }

    public List<Book> getAvailableBooks() {
        List<Book> availableList = new ArrayList<>();
        for (Book b : books) {
            if (b.isAvailable()) {
                availableList.add(b);
            }
        }
        return availableList;
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public String borrowBook(String bookId, String memberId, String pin, int days) {
        Book book = findBookById(bookId);
        if (book == null) {
            return "Book not found.";
        }
        if (!book.isAvailable()) {
            return "This book is already checked out to " + book.getBorrowedByName() + ".";
        }
        Member member = authenticateMember(memberId, pin);
        if (member == null) {
            return "Invalid Member ID or PIN. Check credentials or register a member.";
        }
        int safeDays = Math.max(1, Math.min(60, days));
        LocalDate due = LocalDate.now().plusDays(safeDays);
        book.borrowTo(member.getId(), member.getName(), due);
        return null;
    }

    public String returnBook(String bookId, String memberId, String pin) {
        Book book = findBookById(bookId);
        if (book == null) {
            return "Book not found.";
        }
        if (book.isAvailable()) {
            return "This book is already available in the library.";
        }
        Member member = authenticateMember(memberId, pin);
        if (member == null) {
            return "Invalid Member ID or PIN.";
        }
        if (!member.getId().equalsIgnoreCase(book.getBorrowedById())) {
            return "This book was checked out by Member ID " + book.getBorrowedById()
                    + ". Only that member can return it.";
        }
        book.returnBook();
        return null;
    }
}