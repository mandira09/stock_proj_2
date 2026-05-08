package com.test.EquityAwardTracker.appStarter;

import com.test.EquityAwardTracker.entity.Users;
import com.test.EquityAwardTracker.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EsmInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public EsmInitializer(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (userRepository.existsByUserRole("ESM")) {
            log.info("ESM already exists. Skipping insert.");
            return;
        }

        Users esm = new Users();
        esm.setFirstName("NITEESH");
        esm.setLastName("NAYAK");
        esm.setUsername("NITEESH.NAYAK");
        esm.setPassword(passwordEncoder.encode("Nayak@12"));
        esm.setUserRole("ESM");
        esm.setActive(true);

        userRepository.save(esm);

        log.info("Default ESM account created successfully.");
    }
}

