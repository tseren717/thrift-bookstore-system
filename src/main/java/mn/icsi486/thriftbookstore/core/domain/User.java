package mn.icsi486.thriftbookstore.core.domain;

import java.util.Objects;

/**
 * Core Entity - Хэрэглэгч.
 */
public class User {

    private Long id;
    private String username;
    private String password;
    private UserRole role;

    public User(Long id, String username, String password, UserRole role) {
        this.id = id;
        this.username = requireText(username, "Хэрэглэгчийн нэр заавал бөглөнө");
        this.password = requireText(password, "Нууц үг заавал бөглөнө");
        this.role = Objects.requireNonNull(role, "Хэрэглэгчийн эрх заавал бөглөнө");
    }

    public static User newUser(String username, String password) {
        return new User(null, username, password, UserRole.USER);
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("Энэ хэрэглэгч өмнө нь ID авсан байна");
        }
        this.id = Objects.requireNonNull(id, "ID заавал бөглөнө");
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }

    private static String requireText(String value, String message) {
        String normalized = value == null ? null : value.trim();
        if (normalized == null || normalized.isBlank()) {
            throw new ValidationException(message);
        }
        return normalized;
    }
}
