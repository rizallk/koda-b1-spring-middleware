package com.koda.kodaticket.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.koda.kodaticket.ticket.config.TicketProperties;

@Configuration(proxyBeanMethods = false)
@Profile("dev")
public class DevelopmentConfiguration {
  private static final Logger log = LoggerFactory.getLogger(DevelopmentConfiguration.class);

  @Bean
  public ApplicationRunner developmentStartupLogger(
      TicketProperties properties) {
    return args -> {
      log.info("Development environment is active");

      log.info("Ticket configuration: maxPageSize={}", properties.maxPageSize());
    };
  }
}