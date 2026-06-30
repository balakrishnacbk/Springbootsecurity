package com.enterprisebank.api.config;

import com.enterprisebank.api.account.AccountType;
import com.enterprisebank.api.account.BankAccount;
import com.enterprisebank.api.account.BankAccountRepository;
import com.enterprisebank.api.user.AppUser;
import com.enterprisebank.api.user.AppUserRepository;
import com.enterprisebank.api.user.Role;
import java.math.BigDecimal;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(AppUserRepository userRepository, BankAccountRepository accountRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("customer1").isPresent()) {
                return;
            }

            AppUser customer = userRepository.save(new AppUser(
                    "customer1",
                    "customer1@example.com",
                    passwordEncoder.encode("Password@123"),
                    "Avery Customer",
                    Set.of(Role.CUSTOMER)));
            userRepository.save(new AppUser(
                    "support1",
                    "support1@example.com",
                    passwordEncoder.encode("Password@123"),
                    "Sam Support",
                    Set.of(Role.SUPPORT)));
            userRepository.save(new AppUser(
                    "admin1",
                    "admin1@example.com",
                    passwordEncoder.encode("Password@123"),
                    "Alex Admin",
                    Set.of(Role.ADMIN)));

            accountRepository.save(new BankAccount("1000000001", AccountType.SAVINGS, new BigDecimal("12500.00"), customer));
            accountRepository.save(new BankAccount("1000000002", AccountType.CHECKING, new BigDecimal("3250.50"), customer));
        };
    }
}
