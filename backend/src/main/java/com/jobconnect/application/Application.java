package com.jobconnect.application;

import com.jobconnect.job.JobListing;
import com.jobconnect.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Represents a job application submitted by a Seeker for a JobListing.
 *
 * This entity is a classic "join table with extra columns" pattern.
 * Instead of a plain @ManyToMany between User and JobListing,
 * we use an explicit Application entity so we can store:
 * - cover letter
 * - application status
 * - applied timestamp
 *
 * Unique constraint: one seeker cannot apply to the same job twice.
 */
@Entity
@Table(
    name = "applications",
    uniqueConstraints = {
        // Prevents duplicate applications: same seeker + same job
        @UniqueConstraint(
            name = "uk_seeker_job",
            columnNames = {"seeker_id", "job_listing_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "app_seq")
    @SequenceGenerator(name = "app_seq", sequenceName = "application_sequence", allocationSize = 1)
    private Long id;

    /**
     * The job seeker who applied.
     * Many applications can belong to one user (seeker).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seeker_id", nullable = false)
    private User seeker;

    /**
     * The job listing being applied to.
     * Many applications can be for one job listing.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_listing_id", nullable = false)
    private JobListing jobListing;

    @Column(name = "cover_letter", columnDefinition = "TEXT")
    private String coverLetter;

    /**
     * Application Status (managed by the Employer)
     * Flow: PENDING -> REVIEWING -> SHORTLISTED -> HIRED
     *                           -> REJECTED
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @CreationTimestamp
    @Column(name = "applied_at", updatable = false)
    private LocalDateTime appliedAt;

    // ---- Enum for Application Status ----
    public enum ApplicationStatus {
        PENDING,      // Just submitted, employer hasn't seen it
        REVIEWING,    // Employer is reviewing
        SHORTLISTED,  // Shortlisted for interview
        REJECTED,     // Application rejected
        HIRED         // Offer accepted
    }
}
