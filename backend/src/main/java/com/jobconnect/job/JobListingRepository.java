package com.jobconnect.job;

import com.jobconnect.user.EmployerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Repository for JobListing entity.
 *
 * Page<JobListing> means results come back paginated —
 * great for "Show 10 jobs per page" features.
 * Pageable is passed from the controller (page number, size, sort).
 */
@Repository
public interface JobListingRepository extends JpaRepository<JobListing, Long>, JpaSpecificationExecutor<JobListing> {

    // Find all OPEN listings - public job board
    Page<JobListing> findByStatus(JobListing.ListingStatus status, Pageable pageable);

    // Find all listings posted by a specific employer
    Page<JobListing> findByEmployer(EmployerProfile employer, Pageable pageable);

    // Filter by type (JOB or INTERNSHIP)
    Page<JobListing> findByStatusAndType(
        JobListing.ListingStatus status,
        JobListing.ListingType type,
        Pageable pageable
    );

    // Count job listings by status (e.g. OPEN, CLOSED)
    @org.springframework.transaction.annotation.Transactional
    void deleteBySourceIsNotNull();

    boolean existsBySourceAndExternalId(String source, String externalId);

    long countByStatus(JobListing.ListingStatus status);
}
