package com.traverse.protocoladapter.config;

import com.traverse.protocoladapter.domain.Partner;
import com.traverse.protocoladapter.repository.PartnerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
public class DevSeedConfig {

    @Bean
    CommandLineRunner seedPartners(PartnerRepository partnerRepository) {
        return args -> {
            if (partnerRepository.findByCode("AMEX").isEmpty()) {
                partnerRepository.save(new Partner("AMEX", "Amex Logistics"));
            }
        };
    }
}
