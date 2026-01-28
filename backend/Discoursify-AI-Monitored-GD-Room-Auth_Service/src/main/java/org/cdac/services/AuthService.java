package org.cdac.services;

import org.cdac.authentication.RegisterRequest;
import org.cdac.dto.LoginRequest;
import org.cdac.entity.User;
import org.cdac.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;

/**
 * WHY:
 * This class represents the core business logic layer for authentication.
 * It sits between the controller (API layer) and the database (repository layer).
 * Its job is to:
 * 1. Validate and process user registration
 * 2. Authenticate users during login
 * 3. Generate JWT tokens for authenticated users
 *
 * LINKED WHERE:
 * - Called by: AuthController
 * - Uses: UserRepository (to talk to database)
 * - Uses: JwtService (to generate tokens)
 * - Uses: PasswordEncoder (to hash and verify passwords)
 *
 * WHAT IF:
 * - If this service does NOT exist:
 *   The controller would directly talk to the database and JWT logic,
 *   which breaks the "Separation of Concerns" principle and makes the code
 *   hard to test, maintain, and scale.
 *
 * REAL WORLD MAPPING:
 * This class is like the "Security Office" of a company:
 * - Registration = issuing a new ID card
 * - Login = checking ID + password at the gate
 * - JWT = temporary access pass issued after verification
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    /**
     * WHY:
     * This is the data access layer for User entity.
     * It allows this service to:
     * - Save users
     * - Find users by email
     *
     * LINKED WHERE:
     * - Implementation is provided automatically by Spring Data JPA
     * - Connected to the "users" table in MySQL
     *
     * WHAT IF:
     * - If not used:
     *   You would have to write raw SQL queries manually,
     *   which increases bugs and reduces maintainability.
     *
     * REAL WORLD MAPPING:
     * This is like the "Employee Records Department"
     * where all official user information is stored and retrieved.
     */
    private final UserRepository repo;

    /**
     * WHY:
     * This service handles JWT creation and validation.
     * It is responsible for:
     * - Generating a signed token after successful login
     *
     * LINKED WHERE:
     * - Called in the login() method
     * - Token is later verified in JwtAuthFilter for every request
     *
     * WHAT IF:
     * - If not used:
     *   You would need session-based authentication, which does not scale
     *   well in microservices or distributed systems.
     *
     * REAL WORLD MAPPING:
     * This is like a "Digital Stamp Office" that issues
     * signed entry passes that other services can verify.
     */
    private final JwtService jwt;

    /**
     * WHY:
     * This component is used to:
     * - Convert plain text passwords into secure hashed format
     * - Verify login passwords against stored hashed values
     *
     * LINKED WHERE:
     * - Used in register() to encode password
     * - Used in login() to match password
     *
     * WHAT IF:
     * - If not used:
     *   Passwords would be stored in plain text, which is a major
     *   security risk and unacceptable in production systems.
     *
     * REAL WORLD MAPPING:
     * This is like a "Password Scrambler Machine"
     * that converts real passwords into unreadable codes
     * before storing them in records.
     */
    private final PasswordEncoder encoder;

    /**
     * WHY:
     * Constructor-based dependency injection ensures that:
     * - This service always has all required dependencies
     * - The class is immutable and easier to test
     *
     * LINKED WHERE:
     * - Spring Boot automatically injects:
     *   UserRepository, JwtService, and PasswordEncoder
     *
     * WHAT IF:
     * - If not used:
     *   You might use field injection, which makes unit testing harder
     *   and can cause runtime null pointer issues.
     *
     * REAL WORLD MAPPING:
     * This is like assigning all required staff members
     * to a security office before it starts operating.
     */
    public AuthService(UserRepository repo, JwtService jwt, PasswordEncoder encoder) {
        this.repo = repo;
        this.jwt = jwt;
        this.encoder = encoder;
    }

    /**
     * WHY:
     * This method handles user registration logic.
     * It converts incoming API request data into a database entity
     * and securely stores the user in the system.
     *
     * LINKED WHERE:
     * - Called by: AuthController → POST /api/auth/register
     * - Saves data using: UserRepository
     *
     * WHAT IF:
     * - If this method is not used:
     *   User data would not be validated, secured, or stored properly,
     *   and the system would not be able to authenticate users later.
     *
     * REAL WORLD MAPPING:
     * This is like filling out a "New Employee Form" and then
     * registering that employee into the official company database.
     */
    public void register(RegisterRequest req) {

        /**
         * WHY:
         * Creating a new User entity object that represents
         * a row in the "users" database table.
         *
         * LINKED WHERE:
         * - This object is later passed to repo.save()
         *
         * WHAT IF:
         * - If not created:
         *   There would be no structured object to store in the database.
         *
         * REAL WORLD MAPPING:
         * This is like creating a blank employee file
         * before filling in personal details.
         */
        User user = new User();

        /**
         * WHY:
         * Stores the user's full name in the database.
         *
         * LINKED WHERE:
         * - Comes from RegisterRequest (API request body)
         *
         * WHAT IF:
         * - If skipped:
         *   The system would not know the identity of the user,
         *   only their login credentials.
         *
         * REAL WORLD MAPPING:
         * This is like writing the employee's name
         * on their official ID card.
         */
        user.setName(req.getName());

        /**
         * WHY:
         * Email is used as the unique login identifier.
         *
         * LINKED WHERE:
         * - Used later in login() for finding the user
         *
         * WHAT IF:
         * - If not stored:
         *   The system would not be able to locate the user for authentication.
         *
         * REAL WORLD MAPPING:
         * This is like assigning a unique employee number
         * to find a person in company records.
         */
        user.setEmail(req.getEmail());

        /**
         * WHY:
         * Password is encoded (hashed) before storing for security.
         *
         * LINKED WHERE:
         * - PasswordEncoder provided by Spring Security
         * - Verified later in login()
         *
         * WHAT IF:
         * - If stored as plain text:
         *   Anyone with database access could read user passwords.
         *
         * REAL WORLD MAPPING:
         * This is like locking a password inside a sealed envelope
         * instead of writing it openly in a register.
         */
        user.setPassword(encoder.encode(req.getPassword()));

        /**
         * WHY:
         * Role defines what the user can do in the system.
         * Example roles: HOST, PARTICIPANT, ADMIN
         *
         * LINKED WHERE:
         * - Used later for authorization and access control
         * - Included inside the JWT token
         *
         * WHAT IF:
         * - If not stored:
         *   The system cannot restrict or allow features
         *   based on user permissions.
         *
         * REAL WORLD MAPPING:
         * This is like assigning a job role
         * (Manager, Employee, Security) in a company.
         */
        user.setRole(req.getRole());

        /**
         * WHY:
         * Saves the user object into the database.
         *
         * LINKED WHERE:
         * - Implemented internally by Spring Data JPA
         * - Converts this object into an SQL INSERT statement
         *
         * WHAT IF:
         * - If not called:
         *   The user would never actually exist in the system.
         *
         * REAL WORLD MAPPING:
         * This is like filing the employee form
         * into the company's official record system.
         */
        repo.save(user);
    }

    /**
     * WHY:
     * This method authenticates a user and issues a JWT token.
     *
     * LINKED WHERE:
     * - Called by: AuthController → POST /api/auth/login
     * - Uses: UserRepository, PasswordEncoder, JwtService
     *
     * WHAT IF:
     * - If this method is removed:
     *   Users would not be able to log in,
     *   and no secure access token would be generated.
     *
     * REAL WORLD MAPPING:
     * This is like verifying an ID card at a security gate
     * and then issuing a temporary access badge.
     */
    public String login(LoginRequest req) {

        /**
         * WHY:
         * Finds the user in the database using email.
         *
         * LINKED WHERE:
         * - Uses: UserRepository → findByEmail()
         *
         * WHAT IF:
         * - If user is not found:
         *   The system immediately stops authentication.
         *
         * REAL WORLD MAPPING:
         * This is like searching for a person
         * in the employee registry before allowing entry.
         */
        User user = repo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid login"));

        /**
         * WHY:
         * Verifies that the entered password matches
         * the stored encrypted password.
         *
         * LINKED WHERE:
         * - Uses PasswordEncoder → matches()
         *
         * WHAT IF:
         * - If passwords don't match:
         *   Access is denied immediately.
         *
         * REAL WORLD MAPPING:
         * This is like matching a fingerprint
         * against the one stored in security records.
         */
        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            log.warn("Invalid password for user {}", req.getEmail());
            throw new BadCredentialsException("Invalid credentials");
        }

        /**
         * WHY:
         * Generates a JWT token that contains:
         * - User ID (identity)
         * - User Role (authorization info)
         *
         * LINKED WHERE:
         * - Token is validated in JwtAuthFilter
         * - Used by other microservices for trust
         *
         * WHAT IF:
         * - If token is not generated:
         *   The user would have no way to access secured APIs.
         *
         * REAL WORLD MAPPING:
         * This is like issuing a digitally signed
         * visitor badge that all departments recognize.
         */
        return jwt.generateToken(user.getId(), user.getRole());
    }
}