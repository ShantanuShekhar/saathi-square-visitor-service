package com.saathisquare.visitorservice.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.saathisquare.visitorservice.repository")
@EntityScan(basePackages = "com.saathisquare.visitorservice.model")
public class JpaConfig {
}

