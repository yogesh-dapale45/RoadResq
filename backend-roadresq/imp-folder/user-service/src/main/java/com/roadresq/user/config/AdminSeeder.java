package com.roadresq.user.config;

import com.roadresq.user.entity.Role;
import com.roadresq.user.entity.User;
import com.roadresq.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Admins cannot self-register; one is created on first start. Change the password immediately. */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminSeeder(UserRepository users, PasswordEncoder encoder,
                       @Value("${admin.email}") String email,
                       @Value("${admin.password}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (users.existsByEmail(email)) return;
        User admin = new User();
        admin.setName("Platform Admin");
        admin.setEmail(email);
        admin.setPhone("9000000000");
        admin.setPassword(encoder.encode(password));
        admin.setRole(Role.ADMIN);
        users.save(admin);
    }
}
