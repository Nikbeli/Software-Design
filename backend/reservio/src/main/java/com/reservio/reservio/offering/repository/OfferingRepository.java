package com.reservio.reservio.offering.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.reservio.reservio.offering.model.Offering;
import com.reservio.reservio.offering.model.TypeOffering;

@Repository
public interface OfferingRepository extends JpaRepository<Offering, Long>, JpaSpecificationExecutor<Offering> {
    Optional<Offering> findByTitle(String title);

    Page<Offering> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    List<Offering> findByTypeOffering(TypeOffering type);
}
