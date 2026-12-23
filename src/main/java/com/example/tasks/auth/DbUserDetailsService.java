package com.example.tasks.auth;

import com.example.tasks.entity.UserEntity;
import com.example.tasks.repository.UserJpaRepository;
import java.util.Locale;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DbUserDetailsService implements UserDetailsService {

    private final UserJpaRepository users;

    public DbUserDetailsService(UserJpaRepository users) {
        this.users = users;
    }

    // Spring Security calls this with whatever the user typed as the username.
    // Here, the email.
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        UserEntity user = users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                // Users without a local password (e.g. a future Okta user) cannot log in this
                // way
                .filter(u -> u.getPasswordHash() != null)
                // Same message for "unknown email" and "wrong password", so callers can't tell
                // them apart
                .orElseThrow(() -> new UsernameNotFoundException("Bad credentials"));

        // Spring's User class has the same name as our model.User record, so it is
        // written in full
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRoles().toArray(String[]::new))
                .build();
    }
}
