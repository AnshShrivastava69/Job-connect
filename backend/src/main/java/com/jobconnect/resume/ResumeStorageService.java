package com.jobconnect.resume;

import com.jobconnect.common.exception.BadRequestException;
import com.jobconnect.common.exception.ResourceNotFoundException;
import com.jobconnect.user.SeekerProfile;
import com.jobconnect.user.SeekerProfileRepository;
import com.jobconnect.user.User;
import com.jobconnect.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Handles saving, reading and deleting seeker resume files.
 * Files are stored on disk under app.upload.resume-dir with a random name
 * (the user's original filename is never used as a path) and only metadata is kept in the DB.
 */
@Service
public class ResumeStorageService {

    private static final long MAX_SIZE = 5L * 1024 * 1024; // 5 MB

    private static final Map<String, String> EXT_TO_TYPE = Map.of(
            "pdf", "application/pdf",
            "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "doc", "application/msword"
    );

    private final Path root;
    private final UserRepository userRepository;
    private final SeekerProfileRepository seekerProfileRepository;

    public ResumeStorageService(@Value("${app.upload.resume-dir}") String dir,
                                UserRepository userRepository,
                                SeekerProfileRepository seekerProfileRepository) throws IOException {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(this.root);
        this.userRepository = userRepository;
        this.seekerProfileRepository = seekerProfileRepository;
    }

    @Transactional
    public void store(String email, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please choose a resume file to upload");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BadRequestException("Resume must be 5 MB or smaller");
        }

        String original = file.getOriginalFilename() == null ? "resume" : Paths.get(file.getOriginalFilename()).getFileName().toString();
        String ext = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!EXT_TO_TYPE.containsKey(ext)) {
            throw new BadRequestException("Only PDF, DOC or DOCX files are allowed");
        }
        verifyMagicBytes(file, ext);

        SeekerProfile profile = getProfile(email);
        String storedName = UUID.randomUUID() + "." + ext;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(storedName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BadRequestException("Could not save the file, please try again");
        }

        deleteQuietly(profile.getResumeFileName()); // replace previous resume
        profile.setResumeFileName(storedName);
        profile.setResumeOriginalName(original.length() > 255 ? original.substring(0, 255) : original);
        profile.setResumeContentType(EXT_TO_TYPE.get(ext));
        seekerProfileRepository.save(profile);
    }

    @Transactional
    public void delete(String email) {
        SeekerProfile profile = getProfile(email);
        deleteQuietly(profile.getResumeFileName());
        profile.setResumeFileName(null);
        profile.setResumeOriginalName(null);
        profile.setResumeContentType(null);
        seekerProfileRepository.save(profile);
    }

    /** Resume of the seeker with this email (for the seeker's own download). */
    public StoredResume loadByEmail(String email) {
        return load(getProfile(email));
    }

    /** Resume of a seeker by user id (callers must do their own authorization first). */
    public StoredResume loadByUserId(Long userId) {
        SeekerProfile profile = seekerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Seeker profile not found"));
        return load(profile);
    }

    private StoredResume load(SeekerProfile profile) {
        if (profile.getResumeFileName() == null) {
            throw new ResourceNotFoundException("No resume uploaded");
        }
        try {
            Path path = root.resolve(profile.getResumeFileName()).normalize();
            if (!path.startsWith(root) || !Files.exists(path)) {
                throw new ResourceNotFoundException("Resume file not found");
            }
            return new StoredResume(new UrlResource(path.toUri()),
                    profile.getResumeOriginalName(), profile.getResumeContentType());
        } catch (IOException e) {
            throw new ResourceNotFoundException("Resume file not found");
        }
    }

    private SeekerProfile getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return seekerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Seeker profile not found"));
    }

    private void deleteQuietly(String storedName) {
        if (storedName == null) return;
        try {
            Path p = root.resolve(storedName).normalize();
            if (p.startsWith(root)) Files.deleteIfExists(p);
        } catch (IOException ignored) { }
    }

    /** Checks the file really looks like what its extension claims. */
    private void verifyMagicBytes(MultipartFile file, String ext) {
        byte[] head = new byte[8];
        try (InputStream in = file.getInputStream()) {
            int n = in.read(head);
            if (n < 4) throw new BadRequestException("File is not a valid document");
        } catch (IOException e) {
            throw new BadRequestException("Could not read the file");
        }
        boolean ok = switch (ext) {
            case "pdf" -> head[0] == '%' && head[1] == 'P' && head[2] == 'D' && head[3] == 'F';
            case "docx" -> head[0] == 'P' && head[1] == 'K';
            case "doc" -> (head[0] & 0xFF) == 0xD0 && (head[1] & 0xFF) == 0xCF;
            default -> false;
        };
        if (!ok) throw new BadRequestException("File content does not match a " + ext.toUpperCase() + " document");
    }

    public record StoredResume(Resource resource, String originalName, String contentType) { }
}
