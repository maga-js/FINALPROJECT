package com.ecommerce.config;

import com.ecommerce.entity.Category;
import com.ecommerce.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final CategoryRepository categoryRepository;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            for (String name : List.of("Vitamins", "Minerals", "Proteins", "Supplements")) {
                if (!categoryRepository.existsByNameIgnoreCase(name)) {
                    categoryRepository.save(Category.builder().name(name).build());
                }
            }
        };
    }
}
