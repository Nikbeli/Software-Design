package com.reservio.reservio.users.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservio.reservio.users.entity.Role;
import com.reservio.reservio.users.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findById(long id);

    Optional<User> findByEmail(String email);

    Optional<User> findByFullNameIgnoreCase(String email);

    Page<User> findByRole(Role role, Pageable pageable);
    
    boolean existsByEmail(String email);

    List<User> findByRole(Role role);
}
