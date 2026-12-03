package com.traverse.protocoladapter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ProtocolAdapterApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProtocolAdapterApplication.class, args);
    }

}
