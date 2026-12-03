package com.traverse.protocoladapter.repository;

import com.traverse.protocoladapter.domain.Partner;
import com.traverse.protocoladapter.domain.ShipmentEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ShipmentEventRepository extends JpaRepository<ShipmentEvent, UUID> {

    List<ShipmentEvent> findByReferenceNumber(String referenceNumber);

    List<ShipmentEvent> findByPartnerOrderByOccurredAtDesc(Partner partner, Pageable pageable);
}
