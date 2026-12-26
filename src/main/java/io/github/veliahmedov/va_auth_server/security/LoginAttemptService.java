package io.github.veliahmedov.va_auth_server.security;

import io.github.veliahmedov.va_auth_server.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LoginAttemptService {
    private final UserRepository userRepository;
    private int maxAttempts;
    private int lockMinutes;

    public LoginAttemptService(UserRepository userRepository,
                               @Value("${auth.lockout.max-attempts}") int maxAttempts,
                               @Value("${auth.lockout.minutes}") int lockMinutes) {
        this.userRepository = userRepository;
        this.maxAttempts = maxAttempts;
        this.lockMinutes = lockMinutes;
    }

    public void loginAttemptFailed(String username){
        userRepository.recordFailedAttempts(username, maxAttempts, lockMinutes);
    }

    public void loginAttemptSuccess(String username){
        userRepository.resetFailedAttempts(username);
    }
}
// overall flow of bad credentials:
/*
1. user submit incorrect credentials
2. spring sec load user through CustomUserDetailsService
3. spring sec verify then reject
4. it publishes AuthenticationFailureBadCredentialsEvent (thrown out alongside result)
5. AuthenticationEventListener receives it (when we look up if it has name of us)
6. LoginAttemptService.loginFailed() executes
7. PostgreSQL increments failed_attempts to 1
8. same does happen until 5
9. after fifth (failed_attempts = 5), PostgreSQL set "locked_until = CURRENT_TIMESTAMP + INTERVAL '15 minutes'"
10. when you try 6th time, CustomUserDetailsService checks "boolean locked = userEntity.getLockedUntil() != null && userEntity.getLockedUntil().isAfter(Instant.now());"
11. then .accountLocked(locked), spring reject auth because it is locked
12. after 15 minutes, count revert to 0 and account no longer locked
 */
