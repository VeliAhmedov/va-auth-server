package io.github.veliahmedov.va_auth_server.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    // get needed User via username (Optional, can be non-existent, not to throw null)
    Optional<UserEntity> findByUsername(String username);
    // check for existence of user
    boolean existsByUsername(String username);
    // check for existence of user
    boolean existsByEmail(String email);
}
