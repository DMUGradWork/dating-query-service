package com.grewmeet.dating.datingqueryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories(basePackages = "com.grewmeet.dating.datingqueryservice.repository")
public class DatingQueryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DatingQueryServiceApplication.class, args);
    }

}
