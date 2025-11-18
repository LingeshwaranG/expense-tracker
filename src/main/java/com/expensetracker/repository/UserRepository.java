package com.expensetracker.repository;

import com.expensetracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // login lookup
    User findByUsername(String username);

    // forgot-password lookup
    User findByEmail(String email);

    // check if user already exists
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
