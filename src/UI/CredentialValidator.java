package UI;
// CredentialValidator.java

public class CredentialValidator {
    private static final String SAFE = "^[A-Za-z0-9]+$";

    public static void validate(String userId, String password) throws InvalidCharacterException {
        if (userId == null || password == null)
            throw new InvalidCharacterException("UserID and password required.");
        userId = userId.trim();
        password = password.trim();
        if (userId.isEmpty() || password.isEmpty())
            throw new InvalidCharacterException("UserID and password must not be empty.");
        if (!userId.matches(SAFE))
            throw new InvalidCharacterException("UserID may contain only letters and digits.");
        if (!password.matches(SAFE))
            throw new InvalidCharacterException("Password may contain only letters and digits.");
    }
}
