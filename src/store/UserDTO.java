package store;

import java.io.Serializable;
import java.util.List;

public class UserDTO implements Serializable {
    public String role; // "Librarian" or "Student"
    public String userId;
    public String name;
    public String password;
    public List<String> borrowedBookIds; // Only for students

    public UserDTO(String role, String userId, String name, String password, List<String> borrowedBookIds) {
        this.role = role;
        this.userId = userId;
        this.name = name;
        this.password = password;
        this.borrowedBookIds = borrowedBookIds;
    }
}
