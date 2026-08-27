package fr.simplon.bibliotheque.init;

import fr.simplon.bibliotheque.entity.User;
import fr.simplon.bibliotheque.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String @NonNull ... args) {
        if(!userRepository.existsByEmail("admin@test.fr")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@test.fr");
            admin.setPassword(passwordEncoder.encode("securepassword123"));
            admin.setRole("ADMIN");
            userRepository.save(admin);
        }
    }
}
