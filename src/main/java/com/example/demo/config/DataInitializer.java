package com.example.demo.config;

import com.example.demo.model.Book;
import com.example.demo.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner initData(BookRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Book b1 = new Book(); b1.setTitle("Spring Boot in Action"); b1.setAuthor("Craig Walls"); b1.setPrice(39.99);
                Book b2 = new Book(); b2.setTitle("Effective Java"); b2.setAuthor("Joshua Bloch"); b2.setPrice(45.00);
                Book b3 = new Book(); b3.setTitle("Clean Code"); b3.setAuthor("Robert C. Martin"); b3.setPrice(42.50);
                repository.saveAll(List.of(b1, b2, b3));
                System.out.println("Inserted sample book data.");
            }
        };
    }
}
