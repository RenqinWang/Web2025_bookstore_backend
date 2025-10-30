package com.example.my_backend_1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MyBackend1Application {

    public static void main(String[] args) {
        SpringApplication.run(MyBackend1Application.class, args);
    }

}
