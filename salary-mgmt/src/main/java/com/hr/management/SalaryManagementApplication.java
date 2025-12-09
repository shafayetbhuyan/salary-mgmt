package com.hr.management;

import com.hr.management.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class SalaryManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(SalaryManagementApplication.class, args);
	}

    @Bean
    CommandLineRunner initAdmin(UserService userService) {
        return args -> {
            try {
                userService.loadUserByUsername("admin");
            } catch (UsernameNotFoundException e) {
                userService.registerUser("admin", "admin123", "ADMIN");
                System.out.println("Admin user created: admin / admin123");
            }
        };
    }
}
