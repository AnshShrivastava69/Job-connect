package com.jobconnect.user;

import com.jobconnect.common.exception.ResourceNotFoundException;
import com.jobconnect.user.dto.EmployerProfileDto;
import com.jobconnect.user.dto.SeekerProfileDto;
import com.jobconnect.user.dto.UpdateEmployerProfileRequest;
import com.jobconnect.user.dto.UpdateSeekerProfileRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final SeekerProfileRepository seekerProfileRepository;
    private final EmployerProfileRepository employerProfileRepository;

    // ---- Seeker ----

    public SeekerProfileDto getSeekerProfile(String email) {
        User user = getUserByEmail(email);
        SeekerProfile profile = seekerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Seeker profile not found"));
        return toSeekerDto(user, profile);
    }

    @Transactional
    public SeekerProfileDto updateSeekerProfile(String email, UpdateSeekerProfileRequest request) {
        User user = getUserByEmail(email);
        SeekerProfile profile = seekerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Seeker profile not found"));

        if (request.getFullName() != null)   profile.setFullName(request.getFullName());
        if (request.getBio() != null)        profile.setBio(request.getBio());
        if (request.getSkills() != null)     profile.setSkills(request.getSkills());
        if (request.getResumeLink() != null) profile.setResumeLink(request.getResumeLink());
        if (request.getLocation() != null)   profile.setLocation(request.getLocation());
        if (request.getPhoneNumber() != null) profile.setPhoneNumber(request.getPhoneNumber());

        seekerProfileRepository.save(profile);
        return toSeekerDto(user, profile);
    }

    // ---- Employer ----

    public EmployerProfileDto getEmployerProfile(String email) {
        User user = getUserByEmail(email);
        EmployerProfile profile = employerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Employer profile not found"));
        return toEmployerDto(user, profile);
    }

    @Transactional
    public EmployerProfileDto updateEmployerProfile(String email, UpdateEmployerProfileRequest request) {
        User user = getUserByEmail(email);
        EmployerProfile profile = employerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Employer profile not found"));

        if (request.getCompanyName() != null)  profile.setCompanyName(request.getCompanyName());
        if (request.getDescription() != null)  profile.setDescription(request.getDescription());
        if (request.getWebsite() != null)      profile.setWebsite(request.getWebsite());
        if (request.getLocation() != null)     profile.setLocation(request.getLocation());
        if (request.getIndustry() != null)     profile.setIndustry(request.getIndustry());

        employerProfileRepository.save(profile);
        return toEmployerDto(user, profile);
    }

    // ---- Helpers ----

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private SeekerProfileDto toSeekerDto(User user, SeekerProfile profile) {
        SeekerProfileDto dto = new SeekerProfileDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(profile.getFullName());
        dto.setBio(profile.getBio());
        dto.setSkills(profile.getSkills());
        dto.setResumeLink(profile.getResumeLink());
        dto.setHasResumeFile(profile.getResumeFileName() != null);
        dto.setResumeOriginalName(profile.getResumeOriginalName());
        dto.setLocation(profile.getLocation());
        dto.setPhoneNumber(profile.getPhoneNumber());
        return dto;
    }

    private EmployerProfileDto toEmployerDto(User user, EmployerProfile profile) {
        EmployerProfileDto dto = new EmployerProfileDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setCompanyName(profile.getCompanyName());
        dto.setDescription(profile.getDescription());
        dto.setWebsite(profile.getWebsite());
        dto.setLocation(profile.getLocation());
        dto.setIndustry(profile.getIndustry());
        return dto;
    }
}
