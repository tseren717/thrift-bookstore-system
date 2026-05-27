package mn.icsi486.thriftbookstore.core.ports;

import mn.icsi486.thriftbookstore.core.domain.User;

import java.util.Optional;

/**
 * Output Port / Repository interface - Хэрэглэгч.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findByUsername(String username);
}
