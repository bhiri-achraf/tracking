package com.tracking.tracking.user.service;

import com.tracking.tracking.user.entity.User;
import com.tracking.tracking.user.enums.UserType;
import com.tracking.tracking.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// The public demo: an account that everyone may use, and that can only look.
@Component
@RequiredArgsConstructor
@ConditionalOnBooleanProperty("app.demo.enabled")
public class DemoSetup implements ApplicationRunner {
    // not a secret: it will be shown on the login page
    private static final String EMAIL = "demo@demo.com";
    private static final String PASSWORD = "demo1234";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // at every start: the account works, and it is never more than a viewer
    @Override
    public void run(ApplicationArguments args) {
        User demo = userRepository.findByEmail(EMAIL).orElseGet(User::new);
        demo.setEmail(EMAIL);
        demo.setFirstName("Demo");
        demo.setLastName("Visitor");
        demo.setPasswordHash(passwordEncoder.encode(PASSWORD));
        demo.setRole(UserType.VIEWER);
        demo.setActive(true);
        userRepository.save(demo);
    }
}
