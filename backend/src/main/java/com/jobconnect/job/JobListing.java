package com.jobconnect.job;

import com.jobconnect.application.Application;
import com.jobconnect.user.EmployerProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Job or Internship posting by an Employer.
 *
 * Key design decisions:
 * - type field (JOB vs INTERNSHIP) stored as String enum
 * - status field (OPEN vs CLOSED) to allow employer to pause listings
 * - deadline is a date after which applications should not be accepted
 */
@Entity
@Table(name = "job_listings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobListing {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "job_seq")
    @SequenceGenerator(name = "job_seq", sequenceName = "job_sequence", allocationSize = 1)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    /**
     * Type: JOB or INTERNSHIP
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private ListingType type;

    @Column(length = 100)
    private String location;

    /**
     * e.g. "₹5-8 LPA" or "₹15,000/month"
     * Stored as String for flexibility
     */
    @Column(name = "salary_range", length = 100)
    private String salaryRange;

    /**
     * Required skills, comma-separated
     * e.g. "Java, Spring Boot, PostgreSQL"
     */
    @Column(name = "skills_required", length = 500)
    private String skillsRequired;

    @Column(name = "experience_required", length = 100)
    private String experienceRequired; // e.g. "0-2 years", "Freshers OK"

    @Column(name = "deadline")
    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private ListingStatus status = ListingStatus.OPEN;

    // ---- Imported (external) listings ----
    // null for jobs posted directly by employers on JobConnect

    /** Where the listing came from, e.g. "Remotive", "Arbeitnow", "Adzuna". */
    @Column(name = "source", length = 40)
    private String source;

    /** The id of the listing on the source site (used to avoid duplicate imports). */
    @Column(name = "external_id", length = 120)
    private String externalId;

    /** Link to the original posting - seekers apply there. */
    @Column(name = "external_url", length = 600)
    private String externalUrl;

    /** Company name as shown on the source site. */
    @Column(name = "external_company", length = 150)
    private String externalCompany;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Many job listings belong to one employer.
     * @ManyToOne - many listings, one employer
     * @JoinColumn - the FK column name in job_listings table
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id", nullable = false)
    private EmployerProfile employer;

    /**
     * One listing can have many applications.
     */
    @OneToMany(mappedBy = "jobListing", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Application> applications = new ArrayList<>();

    // ---- Enums ----

    public enum ListingType {
        JOB, INTERNSHIP
    }

    public enum ListingStatus {
        OPEN, CLOSED
    }
}
