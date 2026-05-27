package mn.icsi486.thriftbookstore.core.application;

import mn.icsi486.thriftbookstore.core.domain.User;
import mn.icsi486.thriftbookstore.core.domain.ValidationException;
import mn.icsi486.thriftbookstore.core.ports.UserRepository;

/**
 * Use case / application service layer - Хэрэглэгч.
 */
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Хэрэглэгчийн нэр заавал бөглөнө");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Нууц үг заавал бөглөнө");
        }

        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Хэрэглэгчийн нэр эсвэл нууц үг буруу"));

        if (!user.getPassword().equals(password.trim())) {
            throw new IllegalArgumentException("Хэрэглэгчийн нэр эсвэл нууц үг буруу");
        }

        return user;
    }

    public User registerUser(String username, String password, String confirmPassword) {
        if (username == null || username.trim().length() < 3) {
            throw new ValidationException("Хэрэглэгчийн нэр 3-аас дээш тэмдэгт байх ёстой");
        }
        if (password == null || password.trim().length() < 4) {
            throw new ValidationException("Нууц үг 4-өөс дээш тэмдэгт байх ёстой");
        }
        if (!password.trim().equals(confirmPassword == null ? "" : confirmPassword.trim())) {
            throw new ValidationException("Нууц үг таарахгүй байна");
        }

        if (userRepository.findByUsername(username.trim()).isPresent()) {
            throw new ValidationException("Энэ хэрэглэгчийн нэр бүртгэлтэй байна");
        }

        User user = User.newUser(username.trim(), password.trim());
        return userRepository.save(user);
    }
}
