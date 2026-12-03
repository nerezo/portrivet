package com.traverse.protocoladapter.repository;

import com.traverse.protocoladapter.domain.Partner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PartnerRepository extends JpaRepository<Partner, UUID> {

    Optional<Partner> findByCode(String code);
}
