package com.jobconnect.application;

import com.jobconnect.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Application entity.
 */
@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // All applications by a specific seeker (for "My Applications" page)
    List<Application> findBySeeker(User seeker);

    // All applications for a specific job (for employer dashboard)
    List<Application> findByJobListingId(Long jobListingId);

    // Check if a seeker already applied to a job (prevent duplicate applications)
    boolean existsBySeekerAndJobListingId(User seeker, Long jobListingId);
}
