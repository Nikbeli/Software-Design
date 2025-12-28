package com.reservio.reservio.session.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.reservio.reservio.session.model.Session;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long>, JpaSpecificationExecutor<Session> {
    List<Session> findByOfferingId(Long offeringId);

    Page<Session> findByLocationContainingIgnoreCase(String location, Pageable pageable);

    Optional<Session> findByLocationContainingIgnoreCase(String location);

    List<Session> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
}
