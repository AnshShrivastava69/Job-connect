package com.jobconnect.user;

import jakarta.persistence.*;
import lombok.*;

/**
 * Profile details for users with role SEEKER.
 *
 * This is stored in a SEPARATE table "seeker_profiles" linked to the users table.
 * This separation is a good design practice — keeps the users table clean
 * and allows seekers to have profile-specific data.
 *
 * @OneToOne with @MapsId means this table shares the same primary key as User.
 * seeker_profiles.id = users.id (no separate foreign key column needed)
 */
@Entity
@Table(name = "seeker_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeekerProfile {

    @Id
    private Long id; // Same ID as the User

    /**
     * @OneToOne - one seeker profile belongs to one user
     * @MapsId   - use the User's ID as this entity's primary key
     * @JoinColumn - the foreign key column name in this table
     */
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(columnDefinition = "TEXT")
    private String bio;

    /**
     * Skills stored as a comma-separated string for simplicity.
     * e.g., "Java, Spring Boot, SQL, React"
     * (In production, you'd use a separate skills table)
     */
    @Column(length = 500)
    private String skills;

    @Column(name = "resume_link", length = 300)
    private String resumeLink; // URL to Google Drive, LinkedIn, etc.

    // Uploaded resume file (stored on disk; only the generated name + metadata live in the DB)
    @Column(name = "resume_file_name", length = 100)
    private String resumeFileName;

    @Column(name = "resume_original_name", length = 255)
    private String resumeOriginalName;

    @Column(name = "resume_content_type", length = 100)
    private String resumeContentType;

    @Column(length = 100)
    private String location;

    @Column(name = "phone_number", length = 15)
    private String phoneNumber;
}
