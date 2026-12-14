package com.jobconnect.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository - Spring Data JPA Repository for the User entity.
 *
 * By extending JpaRepository<User, Long>, Spring automatically provides:
 * - save(user)         → INSERT or UPDATE
 * - findById(id)       → SELECT by primary key
 * - findAll()          → SELECT all
 * - delete(user)       → DELETE
 * - count()            → SELECT COUNT(*)
 * ... and many more!
 *
 * You don't write any SQL. Spring generates it at runtime.
 *
 * Custom Methods: Spring also auto-generates queries from method names!
 * findByEmail(email) → SELECT * FROM users WHERE email = ?
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their email address.
     * Used during login to look up the user.
     * Returns Optional<User> — safer than returning null.
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user with this email already exists.
     * Used during registration to prevent duplicate accounts.
     */
    boolean existsByEmail(String email);

    /**
     * Count users by their role (SEEKER, EMPLOYER, ADMIN).
     * Used in Admin dashboard statistics.
     */
    long countByRole(User.Role role);
}
