package com.tracking.tracking.user.service;

import com.tracking.tracking.user.entity.User;
import com.tracking.tracking.user.enums.UserType;
import com.tracking.tracking.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class AdminSetup implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private  final String email;
    private final String password;

    public AdminSetup(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.admin.email}") String email,
                      @Value("${app.admin.password}") String password
                      ){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.toLowerCase(Locale.ROOT);
        this.password = password;
    }
    @Override
    public void run(ApplicationArguments args){
        if(email.isBlank() || password.isBlank()){
            return;
        }
        if(userRepository.existsByEmail(email)){
            return;
        }
        User admin = new User();
        admin.setEmail(email);
        admin.setFirstName("Admin");
        admin.setLastName("tracking");
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(UserType.ADMIN);
        userRepository.save(admin);


    }
}
