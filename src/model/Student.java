package model;

import UI.Authenticator;

import java.util.ArrayList;
import java.util.List;

public class Student extends User implements Authenticator {
    @Override
    public boolean authenticate(String username, String password) {
        return this.userId.equals(username) && this.password.equals(password);
    }

    private List<Book> borrowedBooks;

    public Student(String userId, String name, String password) {
        super(userId, name, password);
        this.borrowedBooks = new ArrayList<>();
    }

    public List<Book> getBorrowedBooks() {
        return borrowedBooks;
    }

    public String viewProfile() {
        return "ID: " + userId + "\nName: " + name + "\nBorrowed books: " + borrowedBooks.size();
    }

    public boolean borrowBook(Book book) {
        if (book == null || !book.isAvailable() || borrowedBooks.contains(book)) {
            return false;
        }
        borrowedBooks.add(book);
        book.setAvailable(false);
        return true;
    }

    public boolean returnBook(Book book) {
        if (book == null || !borrowedBooks.contains(book)) {
            return false;
        }
        borrowedBooks.remove(book);
        book.setAvailable(true);
        return true;
    }

    @Override
    public void displayInfo() {
        System.out.println("Student: " + name);
    }
}
