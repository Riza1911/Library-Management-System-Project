package UI;

// Library.java
import java.util.*;
import java.util.stream.Collectors;
import model.Book;
import model.User;
import model.Student;
import model.Librarian;
import store.DataStore;
import store.UserDTO;

public class Library {
    private static Library instance = null;
    private DataStore store = new DataStore();

    private ArrayList<Book> books;
    private ArrayList<User> users; // runtime objects (Student/Librarian)

    private Library() {
        loadFromStore();
        // if no users exist, create sample librarian & student and persist
        if (users.isEmpty()) {
            users.add(new Librarian("lib1", "Head Librarian", "admin"));
            users.add(new Student("s001", "Alice", "pass1"));
            saveAll();
        }
        if (books.isEmpty()) {
            books.add(new Book("B001", "Introduction to Java", "Author A"));
            books.add(new Book("B002", "Data Structures", "Author B"));
            books.add(new Book("B003", "Algorithms", "Author C"));
            saveAll();
        }
    }

    public static Library getInstance() {
        if (instance == null)
            instance = new Library();
        return instance;
    }

    private void loadFromStore() {
        books = new ArrayList<>(store.readBooks());
        users = new ArrayList<>();
        List<UserDTO> raw = store.readUsersRaw();
        for (UserDTO dto : raw) {
            if ("Librarian".equalsIgnoreCase(dto.role)) {
                users.add(new Librarian(dto.userId, dto.name, dto.password));
            } else {
                Student s = new Student(dto.userId, dto.name, dto.password);
                // rehydrate borrowed books by matching IDs
                if (dto.borrowedBookIds != null) {
                    for (String bid : dto.borrowedBookIds) {
                        Book b = findBookById(bid);
                        if (b != null) {
                            b.setAvailable(false);
                            s.getBorrowedBooks().add(b);
                        }
                    }
                }
                users.add(s);
            }
        }
    }

    private void saveAll() {
        // save books
        store.writeBooks(new ArrayList<>(books));

        // prepare user dtos
        List<UserDTO> dtos = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Librarian) {
                dtos.add(new UserDTO("Librarian", u.getUserId(), u.getName(), u.getPassword(), null));
            } else if (u instanceof Student) {
                List<String> borrowedIds = ((Student) u).getBorrowedBooks()
                        .stream().map(Book::getBookId).collect(Collectors.toList());
                dtos.add(new UserDTO("Student", u.getUserId(), u.getName(), u.getPassword(), borrowedIds));
            }
        }
        store.writeUsersRaw(dtos);
    }

    /* ---- public API methods ---- */

    public List<Book> getBooks() {
        return books;
    }

    public List<User> getUsers() {
        return users;
    }

    public synchronized User authenticate(String userId, String password) {
        for (User u : users) {
            if (u.getUserId().equals(userId) && u.getPassword().equals(password))
                return u;
        }
        return null;
    }

    public synchronized boolean registerUser(User user) {
        if (findUserById(user.getUserId()) != null)
            return false;
        users.add(user);
        saveAll();
        return true;
    }

    public synchronized Book findBookById(String bookId) {
        for (Book b : books)
            if (b.getBookId().equalsIgnoreCase(bookId))
                return b;
        return null;
    }

    public synchronized User findUserById(String userId) {
        for (User u : users)
            if (u.getUserId().equalsIgnoreCase(userId))
                return u;
        return null;
    }

    public synchronized List<Book> searchBooks(String keyword) {
        ArrayList<Book> res = new ArrayList<>();
        if (keyword == null)
            return res;
        String k = keyword.toLowerCase();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(k) ||
                    b.getAuthor().toLowerCase().contains(k) ||
                    b.getBookId().equalsIgnoreCase(keyword)) {
                res.add(b);
            }
        }
        return res;
    }

    public synchronized boolean addBook(Book book) {
        if (findBookById(book.getBookId()) != null)
            return false;
        books.add(book);
        saveAll();
        return true;
    }

    public synchronized boolean removeBook(String bookId) {
        Book b = findBookById(bookId);
        if (b == null || !b.isAvailable())
            return false;
        books.remove(b);
        saveAll();
        return true;
    }

    public synchronized boolean issueBook(String bookId, String userId) {
        Book b = findBookById(bookId);
        User u = findUserById(userId);
        if (b == null || u == null || !b.isAvailable())
            return false;
        if (u instanceof Student) {
            boolean ok = ((Student) u).borrowBook(b);
            if (ok) {
                saveAll();
                return true;
            }
        }
        return false;
    }

    public synchronized boolean returnBook(String bookId, String userId) {
        Book b = findBookById(bookId);
        User u = findUserById(userId);
        if (b == null || u == null)
            return false;
        if (u instanceof Student) {
            boolean ok = ((Student) u).returnBook(b);
            if (ok) {
                saveAll();
                return true;
            }
        }
        return false;
    }

    public synchronized boolean deleteUser(String userId) {
        User u = findUserById(userId);
        if (u == null || u instanceof Librarian)
            return false;
        users.remove(u);
        saveAll();
        return true;
    }
}
