package org.example.config;

import org.example.domain.Role;
import org.example.domain.User;
import org.example.repository.RoleRepository;
import org.example.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));

        if (!userRepository.existsByLogin("user1")) {
            User user1 = new User("user1", passwordEncoder.encode("pass1"));
            user1.setRoles(Set.of(userRole));
            userRepository.save(user1);
        }
        if (!userRepository.existsByLogin("user2")) {
            User user2 = new User("user2", passwordEncoder.encode("pass2"));
            user2.setRoles(Set.of(userRole));
            userRepository.save(user2);
        }
        if (!userRepository.existsByLogin("admin")) {
            User admin = new User("admin", passwordEncoder.encode("adminpass"));
            admin.setRoles(Set.of(adminRole));
            userRepository.save(admin);
        }
    }
}