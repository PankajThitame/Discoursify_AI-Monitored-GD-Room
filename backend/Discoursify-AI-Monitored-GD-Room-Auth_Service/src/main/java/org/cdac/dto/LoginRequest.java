package org.cdac.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * WHY:
 * This DTO carries login data from the client to the backend.
 *
 * LINKED WHERE:
 * - Used by: AuthController → /api/auth/login
 * - Processed by: AuthService.login()
 *
 * WHAT IF:
 * - If not used:
 *   Controllers would directly depend on database entities,
 *   breaking clean architecture.
 *
 * REAL WORLD MAPPING:
 * This is like a "Login Form" handed to the security desk.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LoginRequest {

    /**
     * WHY:
     * Stores user's email as the login identifier.
     *
     * LINKED WHERE:
     * - Used to find user in database
     *
     * WHAT IF:
     * - If invalid:
     *   Login is rejected before processing.
     *
     * REAL WORLD MAPPING:
     * This is like writing your official ID number on a login form.
     */
    @Email
    @NotBlank
    @JsonAlias({"username"})
    private String email;

    /**
     * WHY:
     * Stores the user's plain password for verification.
     *
     * LINKED WHERE:
     * - Checked using PasswordEncoder in AuthService
     *
     * WHAT IF:
     * - If missing:
     *   Authentication cannot be performed.
     *
     * REAL WORLD MAPPING:
     * This is like entering a secret PIN at a security gate.
     */
    @NotBlank
    private String password;

    // Getters & Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}