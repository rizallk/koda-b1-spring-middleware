package com.koda.kodaticket.storage.config;

import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Configuration(proxyBeanMethods = false)
public class FileDetectionConfiguration {
  private static final Logger log = LoggerFactory.getLogger(FileDetectionConfiguration.class);

  @Bean
  @Lazy
  public Tika tika() {
    log.info("Initializing Apache Tika bean");

    return new Tika();
  }

  // @Bean
  // @Profile("dev")
  // @DependsOn("taka")
  // public ApplicationRunner tikaDemoRunner(
  // ObjectProvider<Tika> provider) {
  // return args -> {
  // if (args.containsOption("demo-tika")) {
  // provider.getObject();
  // log.info("Apache Tika bean requested");
  // }
  // };
  // }
}
