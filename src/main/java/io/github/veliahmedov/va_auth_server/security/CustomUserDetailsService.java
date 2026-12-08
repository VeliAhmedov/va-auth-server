package io.github.veliahmedov.va_auth_server.security;

import io.github.veliahmedov.va_auth_server.user.UserEntity;
import io.github.veliahmedov.va_auth_server.user.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
// it loads app users and convert them into Spring Security "userDetails" for it to understand
// it does work of userDetails as well so no need to create custom userDetails
@Service
public class CustomUserDetailsService implements UserDetailsService {
    // user entity db has id, username ... roles but Spring Security only excepts userDetails object
    // service acts as a bridge:
    // PostgreSQL (user entity) -> userRepo (findByUsername) -> CustomUserDetailsService (convert entity to spring sec readable) -> Spring Sec userDetails (username, password and etc.)
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    // when user try to auth via usernam and password, Spring Security call this method to retrieve info about it
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // find user
        UserEntity userEntity = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("UserEntity: " + username + " not found"));
        // check if account locked or not ( = null -> not locked, if after still locked, if not it expired)
        boolean locked = userEntity.getLockedUntil() != null && userEntity.getLockedUntil().isAfter(Instant.now());
        // User isn't entity, it is built in representation of UserDetails (reason why I renamed user to userEntity)
        // provide user with credentials (User is spring sec's class that impls userDetails which we need for spring sec to understand)
        return User.withUsername(userEntity.getUsername())    // User -> spring sec's User not User JPA entity
                .password(userEntity.getPasswordHash())
                .disabled(!userEntity.isEnabled())          // disabl auth if user is disabled
                .accountLocked(locked)
                // convert db roles (USER, ADMIN) into Spring Security authorities (ROLE_USER, ROLE_ADMIN)
                .authorities(userEntity.getRoles().stream()
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                        .toList())
                .build();
    }
}

// return User. is used for conversion from UserEntity -> UserDetails for Spring sec user:
// username = getUsername() and etc
// for whole auth proccess, Spring sec:
// 1. call CustomUserDetailsService
// 2. retrieve UserDetails created from UserEntity
// 3. verify submitted password via PasswordEncoder
// 4. check account status (locked or not)
// 5. establish auth identity (Authentication)
// Authentication contains:
// 1. Principal (username), this represents identity of authed user (Authentication principal = ctx.getPrincipal() -> principal.getName())
// 2. Authorities (ROLE_USER, ROLE_ADMIN) (principal.getAuthorities())
// 3. Authentication status (Authenticated) (it is stored in -> SecurityContextHolder.getContext().getAuthentication())
