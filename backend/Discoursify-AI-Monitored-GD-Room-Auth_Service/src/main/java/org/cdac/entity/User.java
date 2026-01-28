package org.cdac.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * WHY:
 * Represents the User domain object and maps directly to the "users" table in the database.
 *
 * LINKED WHERE:
 * - Used by: UserRepository (data access)
 * - Used by: AuthService (business logic)
 * - Managed by: JPA/Hibernate
 *
 * WHAT IF:
 * - If not present:
 *   The application would not know how to convert Java objects into database rows.
 *
 * REAL WORLD MAPPING:
 * This is like an "Official Employee Record" stored in a company database.
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class User {

    /**
     * WHY:
     * Primary key that uniquely identifies each user.
     *
     * LINKED WHERE:
     * - Used by JPA as the row identifier
     * - Used in JWT as user identity
     *
     * WHAT IF:
     * - Without this:
     *   Records cannot be uniquely referenced.
     *
     * REAL WORLD MAPPING:
     * This is like an "Employee ID Number".
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * WHY:
     * Stores the user's full name for display and identification.
     *
     * LINKED WHERE:
     * - Used in frontend UI and reports
     *
     * WHAT IF:
     * - If missing:
     *   Users become anonymous in the system.
     *
     * REAL WORLD MAPPING:
     * This is like the name printed on an ID card.
     */
    private String name;

    /**
     * WHY:
     * Acts as the unique login identifier.
     *
     * LINKED WHERE:
     * - Used in login and registration
     * - Enforced unique by database
     *
     * WHAT IF:
     * - If not unique:
     *   Login conflicts and data inconsistency occur.
     *
     * REAL WORLD MAPPING:
     * This is like a unique official email ID in a company.
     */
    @Column(unique = true)
    private String email;

    /**
     * WHY:
     * Stores encrypted password for authentication.
     *
     * LINKED WHERE:
     * - Used by PasswordEncoder during login
     *
     * WHAT IF:
     * - If plain text:
     *   Major security risk.
     *
     * REAL WORLD MAPPING:
     * This is like a sealed password vault entry.
     */
    private String password;

    /**
     * WHY:
     * Defines what actions the user can perform.
     *
     * LINKED WHERE:
     * - Included in JWT
     * - Used for authorization
     *
     * WHAT IF:
     * - If missing:
     *   No access control is possible.
     *
     * REAL WORLD MAPPING:
     * This is like a job role (Admin, Staff, Guest).
     */
    private String role;
}
