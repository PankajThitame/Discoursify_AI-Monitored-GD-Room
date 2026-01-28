package org.cdac.repository;

import java.util.Optional;

import org.cdac.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * WHY:
 * This interface represents the Data Access Layer (Repository) for the User entity.
 * It acts as a bridge between the application and the database.
 * Instead of writing SQL manually, we define method signatures
 * and Spring Data JPA automatically generates the required queries.
 *
 * LINKED WHERE:
 * - Used by: AuthService
 * - Connected to: User entity (which maps to the "users" table in MySQL)
 * - Implemented internally by: Spring Data JPA at runtime
 *
 * WHAT IF:
 * - If this repository does not exist:
 *   The service layer would need to write raw SQL or JDBC code,
 *   which increases complexity, bugs, and maintenance effort.
 *
 * REAL WORLD MAPPING:
 * This is like the "Records Office" in a company:
 * - You submit a request like "Find employee by email"
 * - The office knows how to search the physical files and return the result
 * - You don’t need to know how the filing system works internally
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * WHY:
     * This method retrieves a user based on their email address.
     * Email acts as the unique login identifier in the system.
     *
     * LINKED WHERE:
     * - Used in: AuthService.login()
     * - Maps to: SELECT * FROM users WHERE email = ?
     *
     * WHAT IF:
     * - If this method does not exist:
     *   The system would not be able to locate users during login,
     *   and authentication would fail.
     *
     * REAL WORLD MAPPING:
     * This is like asking the records office:
     * "Find the employee file using their official email ID."
     */
    Optional<User> findByEmail(String email);

    /**
     * WHY:
     * This method checks whether a user already exists with a given email.
     * It is typically used during registration to prevent duplicate accounts.
     *
     * LINKED WHERE:
     * - Used in: AuthService.register() (or should be used for validation)
     * - Maps to: SELECT COUNT(*) > 0 FROM users WHERE email = ?
     *
     * WHAT IF:
     * - If this method is not used:
     *   Multiple users could register with the same email,
     *   leading to data inconsistency and login conflicts.
     *
     * REAL WORLD MAPPING:
     * This is like asking the records office:
     * "Is there already an employee registered with this email address?"
     * before creating a new file.
     */
    boolean existsByEmail(String email);
}
