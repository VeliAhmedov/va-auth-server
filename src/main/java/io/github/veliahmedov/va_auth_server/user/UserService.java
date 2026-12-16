package io.github.veliahmedov.va_auth_server.user;

import io.github.veliahmedov.va_auth_server.exception.RegistrationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicy passwordPolicy;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, PasswordPolicy passwordPolicy) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordPolicy = passwordPolicy;
    }
    // registration of user
    @Transactional
    public void register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(); // emails aren't case-sensitive
        validateRegistration(request, username, email);
        // user entity
        UserEntity u = new UserEntity();
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(request.password()));
        u.setRoles(new HashSet<>(Set.of("USER")));
        try {
            // saveAndFlush() forces the SQL insert to be sent now
            userRepository.saveAndFlush(u);  // flush used so duplicate is caught here not in commit to prevent race condition
        }catch (DataIntegrityViolationException dive){
            throw new RegistrationException(Map.of("", "Could not create the account, please try again"));
        }
    }

    private void validateRegistration(RegisterRequest request, String username, String email){
        // collecting errors in here, LinkedHashMap chosen because we want to keep insertion order to it can be displayed in order
        Map<String, String> errors = new LinkedHashMap<>();

        // password and confirmation match
        if (!request.password().equals(request.confirmPassword())) {
            errors.put("confirmPassword", "Passwords do not match");
        }
        // password doesn't violate policy
        passwordPolicy.violation(username, request.password())
                .ifPresent(message -> errors.put("password", message));
        // username already not registered
        if (userRepository.existsByUsername(username)) {
            errors.put("username", "Username is already taken");
        }
        // email already not registered
        if (userRepository.existsByEmail(email)) {
            errors.put("email", "Email is already taken");
        }
        if (!errors.isEmpty()) {
            throw new RegistrationException(errors);
        }
    }

}
