package com.jobconnect.job;

import com.jobconnect.common.exception.BadRequestException;
import com.jobconnect.common.exception.ResourceNotFoundException;
import com.jobconnect.job.dto.CreateJobRequest;
import com.jobconnect.job.dto.JobListingDto;
import com.jobconnect.job.dto.UpdateJobRequest;
import com.jobconnect.user.EmployerProfile;
import com.jobconnect.user.EmployerProfileRepository;
import com.jobconnect.user.SeekerProfileRepository;
import com.jobconnect.user.User;
import com.jobconnect.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobListingService {

    private final JobListingRepository jobListingRepository;
    private final UserRepository userRepository;
    private final EmployerProfileRepository employerProfileRepository;
    private final SeekerProfileRepository seekerProfileRepository;

    // Public: get all open listings (paginated)
    /**
     * Search open listings. Every filter is optional.
     *  q        - matches title, description, required skills or company name
     *  location - partial match on the job location
     *  skill    - partial match on the required skills
     * If a seeker is logged in, each result also carries a skill match score.
     */
    public Page<JobListingDto> searchOpenListings(String q, String location, String skill,
                                                  JobListing.ListingType type,
                                                  String viewerEmail, Pageable pageable) {
        Specification<JobListing> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("status"), JobListing.ListingStatus.OPEN));

            if (type != null) p.add(cb.equal(root.get("type"), type));

            if (hasText(location)) {
                p.add(cb.like(cb.lower(root.get("location")), like(location)));
            }
            if (hasText(skill)) {
                p.add(cb.like(cb.lower(root.get("skillsRequired")), like(skill)));
            }
            if (hasText(q)) {
                var employer = root.join("employer", JoinType.LEFT);
                String pattern = like(q);
                p.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("skillsRequired")), pattern),
                        cb.like(cb.lower(employer.get("companyName")), pattern)
                ));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };

        String seekerSkills = findSeekerSkills(viewerEmail);
        return jobListingRepository.findAll(spec, pageable).map(l -> toDto(l, seekerSkills));
    }

    public JobListingDto getListingById(Long id, String viewerEmail) {
        JobListing listing = jobListingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job listing not found with id: " + id));
        return toDto(listing, findSeekerSkills(viewerEmail));
    }

    public Page<JobListingDto> getMyListings(String email, Pageable pageable) {
        EmployerProfile employer = getEmployerProfileByEmail(email);
        return jobListingRepository.findByEmployer(employer, pageable).map(this::toDto);
    }

    // Employer: create a new listing
    @Transactional
    public JobListingDto createListing(String email, CreateJobRequest request) {
        EmployerProfile employer = getEmployerProfileByEmail(email);

        JobListing listing = JobListing.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType())
                .location(request.getLocation())
                .salaryRange(request.getSalaryRange())
                .skillsRequired(request.getSkillsRequired())
                .experienceRequired(request.getExperienceRequired())
                .deadline(request.getDeadline())
                .employer(employer)
                .status(JobListing.ListingStatus.OPEN)
                .build();

        return toDto(jobListingRepository.save(listing));
    }

    // Employer: update own listing
    @Transactional
    public JobListingDto updateListing(String email, Long listingId, UpdateJobRequest request) {
        JobListing listing = getListingOwnedByEmployer(email, listingId);

        if (request.getTitle() != null)              listing.setTitle(request.getTitle());
        if (request.getDescription() != null)        listing.setDescription(request.getDescription());
        if (request.getType() != null)               listing.setType(request.getType());
        if (request.getLocation() != null)           listing.setLocation(request.getLocation());
        if (request.getSalaryRange() != null)        listing.setSalaryRange(request.getSalaryRange());
        if (request.getSkillsRequired() != null)     listing.setSkillsRequired(request.getSkillsRequired());
        if (request.getExperienceRequired() != null) listing.setExperienceRequired(request.getExperienceRequired());
        if (request.getDeadline() != null)           listing.setDeadline(request.getDeadline());
        if (request.getStatus() != null)             listing.setStatus(request.getStatus());

        return toDto(jobListingRepository.save(listing));
    }

    // Employer/Admin: delete a listing
    @Transactional
    public void deleteListing(Long listingId) {
        if (!jobListingRepository.existsById(listingId)) {
            throw new ResourceNotFoundException("Job listing not found with id: " + listingId);
        }
        jobListingRepository.deleteById(listingId);
    }

    // ---- Helpers ----

    private EmployerProfile getEmployerProfileByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return employerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Employer profile not found"));
    }

    private JobListing getListingOwnedByEmployer(String email, Long listingId) {
        EmployerProfile employer = getEmployerProfileByEmail(email);
        JobListing listing = jobListingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Job listing not found"));

        if (!listing.getEmployer().getId().equals(employer.getId())) {
            throw new BadRequestException("You can only edit your own listings");
        }
        return listing;
    }

    private static boolean hasText(String v) {
        return v != null && !v.isBlank();
    }

    /** Builds a safe LIKE pattern: lower-cased, with % and _ escaped. */
    private static String like(String v) {
        String t = v.trim().toLowerCase(Locale.ROOT).replace("%", "").replace("_", "");
        return "%" + t + "%";
    }

    /** Skills of the logged-in seeker, or null when the viewer is anonymous / not a seeker. */
    private String findSeekerSkills(String email) {
        if (email == null) return null;
        return userRepository.findByEmail(email)
                .flatMap(u -> seekerProfileRepository.findByUserId(u.getId()))
                .map(sp -> sp.getSkills() == null ? "" : sp.getSkills())
                .orElse(null);
    }

    public JobListingDto toDto(JobListing listing) {
        return toDto(listing, null);
    }

    public JobListingDto toDto(JobListing listing, String seekerSkills) {
        JobListingDto dto = new JobListingDto();
        dto.setId(listing.getId());
        dto.setTitle(listing.getTitle());
        dto.setDescription(listing.getDescription());
        dto.setType(listing.getType());
        dto.setLocation(listing.getLocation());
        dto.setSalaryRange(listing.getSalaryRange());
        dto.setSkillsRequired(listing.getSkillsRequired());
        dto.setExperienceRequired(listing.getExperienceRequired());
        dto.setDeadline(listing.getDeadline());
        dto.setStatus(listing.getStatus());
        dto.setCreatedAt(listing.getCreatedAt());
        dto.setEmployerId(listing.getEmployer().getId());
        dto.setCompanyName(listing.getExternalCompany() != null
                ? listing.getExternalCompany()
                : listing.getEmployer().getCompanyName());
        dto.setSource(listing.getSource());
        dto.setExternalUrl(listing.getExternalUrl());
        dto.setCompanyLocation(listing.getEmployer().getLocation());
        dto.setIndustry(listing.getEmployer().getIndustry());

        if (seekerSkills != null) {
            SkillMatcher.Result r = SkillMatcher.match(listing.getSkillsRequired(), seekerSkills);
            if (r != null) {
                dto.setMatchScore(r.score());
                dto.setMatchedSkills(r.matched());
                dto.setMissingSkills(r.missing());
            }
        }
        return dto;
    }
}
