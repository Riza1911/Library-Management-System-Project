package model;

import UI.Authenticator;

public class Librarian extends User implements Authenticator {
    @Override
    public boolean authenticate(String username, String password) {
        return this.userId.equals(username) && this.password.equals(password);
    }

    public Librarian(String userId, String name, String password) {
        super(userId, name, password);
    }

    @Override
    public void displayInfo() {
        System.out.println("Librarian: " + name);
    }
}
