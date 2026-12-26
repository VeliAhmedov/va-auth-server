package io.github.veliahmedov.va_auth_server.user;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // Increment failed attempts and lock after 5 failures
    @Modifying
    @Transactional       // it is used in repo, instead of service as @Modifying needs for repo
    @Query(value = """
            UPDATE users
            SET failed_attempts =
                    CASE
                        WHEN locked_until IS NOT NULL
                             AND locked_until <= CURRENT_TIMESTAMP
                        THEN 1
                        ELSE failed_attempts + 1
                    END,
                locked_until =
                    CASE
                        WHEN (
                            CASE
                                WHEN locked_until IS NOT NULL
                                     AND locked_until <= CURRENT_TIMESTAMP
                                THEN 1
                                ELSE failed_attempts + 1
                            END
                        ) >= :max
                        THEN CURRENT_TIMESTAMP + make_interval(mins => :lockMinutes)
                        ELSE NULL
                    END,
                updated_at = CURRENT_TIMESTAMP
            WHERE username = :username
              AND (locked_until IS NULL OR locked_until <= CURRENT_TIMESTAMP)
            """, nativeQuery = true) // "nativeQuery = true" is used for PostgreSQL specific syntax instead of JPQL
    int recordFailedAttempts(@Param("username") String username, @Param("max") int max, @Param("lockMinutes") int lockMinutes);

    // Reset the counter back to 0, after successful authentication
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE users
            SET failed_attempts = 0,
                locked_until = NULL,
                updated_at = CURRENT_TIMESTAMP
            WHERE username = :username
             AND (failed_attempts > 0 OR locked_until IS NOT NULL)
            """, nativeQuery = true)
    // successful login won't update the database if account has 0 failed attempts no active lock to prevent unnecessary update
    int resetFailedAttempts(@Param("username") String username);
}
