package com.jobconnect.user;

import com.jobconnect.job.JobListing;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Profile details for users with role EMPLOYER.
 * Stores company information for the employer.
 */
@Entity
@Table(name = "employer_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployerProfile {

    @Id
    private Long id; // Same ID as the User

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 200)
    private String website;

    @Column(length = 100)
    private String location;

    @Column(length = 100)
    private String industry;

    /**
     * One employer can post many job listings.
     * mappedBy = "employer" refers to the 'employer' field inside JobListing.
     */
    @OneToMany(mappedBy = "employer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<JobListing> jobListings = new ArrayList<>();
}
