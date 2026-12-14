package com.jobconnect.admin;

import com.jobconnect.admin.dto.StatsDto;
import com.jobconnect.application.ApplicationRepository;
import com.jobconnect.job.JobListing;
import com.jobconnect.job.JobListingRepository;
import com.jobconnect.user.User;
import com.jobconnect.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final JobListingRepository jobListingRepository;
    private final ApplicationRepository applicationRepository;

    public StatsDto getPlatformStats() {
        long totalUsers = userRepository.count();
        long seekers = userRepository.countByRole(User.Role.ROLE_SEEKER);
        long employers = userRepository.countByRole(User.Role.ROLE_EMPLOYER);
        long totalJobs = jobListingRepository.count();
        long openJobs = jobListingRepository.countByStatus(JobListing.ListingStatus.OPEN);
        long totalApplications = applicationRepository.count();

        return StatsDto.builder()
                .totalUsers(totalUsers)
                .totalSeekers(seekers)
                .totalEmployers(employers)
                .totalJobListings(totalJobs)
                .openListings(openJobs)
                .totalApplications(totalApplications)
                .build();
    }

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }
}
