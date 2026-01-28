package org.cdac.authentication;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * WHY:
 * This DTO carries user registration data from the client to the backend.
 *
 * LINKED WHERE:
 * - Used by: AuthController → /api/auth/register
 * - Processed by: AuthService.register()
 *
 * WHAT IF:
 * - If not used:
 *   Controllers would directly expose database entities,
 *   breaking clean architecture and security.
 *
 * REAL WORLD MAPPING:
 * This is like a "New User Registration Form" at a security desk.
 */
public class RegisterRequest {

    /**
     * WHY:
     * Stores the user's full name.
     *
     * LINKED WHERE:
     * - Saved into User entity
     *
     * REAL WORLD MAPPING:
     * This is like writing your name on an ID form.
     */
    @NotBlank
    @Size(min = 2, max = 100)
    private String name;

    /**
     * WHY:
     * Stores the user's email as unique login identifier.
     *
     * LINKED WHERE:
     * - Used for login and validation
     *
     * REAL WORLD MAPPING:
     * This is like providing your official contact ID.
     */
    @Email
    @NotBlank
    private String email;

    /**
     * WHY:
     * Stores the user's plain password for encryption.
     *
     * LINKED WHERE:
     * - Encoded using PasswordEncoder in AuthService
     *
     * REAL WORLD MAPPING:
     * This is like choosing a secret PIN.
     */
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    /**
     * WHY:
     * Defines what access level the user will have.
     *
     * LINKED WHERE:
     * - Saved into User entity
     * - Added to JWT token
     *
     * REAL WORLD MAPPING:
     * This is like selecting your job role on a form.
     */
    @NotBlank
    private String role;

    // Getters & Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
