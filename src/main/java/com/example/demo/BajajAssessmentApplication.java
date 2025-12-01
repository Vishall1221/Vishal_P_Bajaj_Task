package com.example.demo;

import com.example.demo.service.BajajQualifierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BajajAssessmentApplication implements CommandLineRunner {

    @Autowired
    private BajajQualifierService qualifierService;

    public static void main(String[] args) {
        SpringApplication.run(BajajAssessmentApplication.class, args);
    }

    @Override
    public void run(String... args) {
        qualifierService.execute();
    }
}
