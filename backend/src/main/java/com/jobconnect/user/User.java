package com.jobconnect.user;

import com.jobconnect.application.Application;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a registered user in the system.
 *
 * This is a JPA Entity — Hibernate will create a "users" table in PostgreSQL
 * based on this class definition.
 *
 * Key JPA Annotations:
 * @Entity    - marks this class as a database table
 * @Table     - specifies the table name
 * @Id        - marks the primary key field
 * @GeneratedValue - auto-generate the ID (PostgreSQL SEQUENCE strategy)
 * @Column    - configure column properties (nullable, unique, length)
 * @Enumerated - store Java enum as a String in the DB
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", sequenceName = "user_sequence", allocationSize = 1)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password; // stored as BCrypt hash — never plain text!

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ---- Relationships ----

    /**
     * One User -> One SeekerProfile (optional, only if role = SEEKER)
     * cascade = ALL means: if we save/delete User, the profile is also saved/deleted
     * fetch = LAZY means: don't load the profile unless we explicitly ask for it (better performance)
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private SeekerProfile seekerProfile;

    /**
     * One User -> One EmployerProfile (optional, only if role = EMPLOYER)
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private EmployerProfile employerProfile;

    /**
     * One Seeker -> Many Applications
     */
    @OneToMany(mappedBy = "seeker", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Application> applications = new ArrayList<>();

    // ---- Enum for user roles ----
    public enum Role {
        ROLE_SEEKER,
        ROLE_EMPLOYER,
        ROLE_ADMIN
    }
}
