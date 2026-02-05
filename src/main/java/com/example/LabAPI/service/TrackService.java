package com.example.LabAPI.service;

import com.example.LabAPI.model.Track;
import com.example.LabAPI.repository.TrackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.*;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TrackService {
    
    private static final Logger log = LoggerFactory.getLogger(TrackService.class);
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".mp3", ".wav", ".ogg");
    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024; // 20MB
    
    @Autowired 
    private TrackRepository trackRepository;
    
    @Value("${app.upload.dir:storage/uploads}")
    private String uploadDir;
    
    private Path getRootLocation() {
        return Paths.get(uploadDir);
    }

    public List<Track> findTracksByUser(Long userId) {
        log.debug("Fetching tracks for user ID: {}", userId);
        return trackRepository.findByUserId(userId);
    }

    public Track saveTrack(MultipartFile file, String title, Long userId) throws IOException {
        // Validate file
        validateFile(file);
        
        Path rootLocation = getRootLocation();
        if (!Files.exists(rootLocation)) {
            Files.createDirectories(rootLocation);
            log.info("Created upload directory: {}", rootLocation);
        }

        // Sanitize filename
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new IllegalArgumentException("Filename cannot be empty");
        }
        
        String cleanName = originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
        String fileName = UUID.randomUUID() + "_" + cleanName;
        
        try {
            Path destinationFile = rootLocation.resolve(fileName).normalize().toAbsolutePath();
            
            if (!destinationFile.getParent().equals(rootLocation.toAbsolutePath())) {
                throw new SecurityException("Cannot store file outside designated directory");
            }
            
            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
            log.info("File saved: {} for user ID: {}", fileName, userId);
        } catch (IOException e) {
            log.error("Failed to save file: {}", fileName, e);
            throw new IOException("Failed to save file: " + e.getMessage());
        }

        // Generate dynamic URL
        String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/")
                .path(fileName)
                .toUriString();

        Track track = new Track();
        track.setTitle(title);
        track.setUrl(fileDownloadUri);
        track.setUserId(userId);
        
        Track savedTrack = trackRepository.save(track);
        log.info("Track created with ID: {} for user ID: {}", savedTrack.getId(), userId);
        
        return savedTrack;
    }

    public void deleteTrackSafe(Long trackId, Long userId) {
        log.debug("Delete request for track ID: {} by user ID: {}", trackId, userId);
        
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> {
                    log.warn("Track not found: {}", trackId);
                    return new IllegalArgumentException("Track not found with ID: " + trackId);
                });
        
        if (!track.getUserId().equals(userId)) {
            log.warn("Unauthorized delete attempt: user {} tried to delete track {} owned by user {}", 
                userId, trackId, track.getUserId());
            throw new IllegalArgumentException("You do not have permission to delete this track");
        }

        // Delete physical file
        try {
            String fileName = track.getUrl().substring(track.getUrl().lastIndexOf("/") + 1);
            Path filePath = getRootLocation().resolve(fileName);
            
            if (Files.deleteIfExists(filePath)) {
                log.info("Deleted file: {}", fileName);
            } else {
                log.warn("File not found for deletion: {}", fileName);
            }
        } catch (IOException e) {
            log.error("Failed to delete file for track ID: {}", trackId, e);
        }

        trackRepository.delete(track);
        log.info("Track deleted: {} by user ID: {}", trackId, userId);
    }
    
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }
        
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of 20MB");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("Filename cannot be null");
        }
        
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("File type not allowed. Allowed types: " + ALLOWED_EXTENSIONS);
        }
        
        log.debug("File validation passed: {}", originalFilename);
    }

    public org.springframework.core.io.Resource loadTrackAsResource(Long trackId, Long userId) {
        log.debug("Loading track {} for streaming by user {}", trackId, userId);
        
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> {
                    log.warn("Track not found: {}", trackId);
                    return new IllegalArgumentException("Track not found with ID: " + trackId);
                });
        
        if (!track.getUserId().equals(userId)) {
            log.warn("Unauthorized stream attempt: user {} tried to stream track {} owned by user {}", 
                userId, trackId, track.getUserId());
            throw new IllegalArgumentException("You do not have permission to access this track");
        }

        try {
            String fileName = track.getUrl().substring(track.getUrl().lastIndexOf("/") + 1);
            Path filePath = getRootLocation().resolve(fileName).normalize();
            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                log.debug("Track file loaded successfully: {}", fileName);
                return resource;
            } else {
                log.error("Track file not found or not readable: {}", fileName);
                throw new IllegalArgumentException("Track file not found");
            }
        } catch (java.net.MalformedURLException e) {
            log.error("Error loading track file for track ID: {}", trackId, e);
            throw new IllegalArgumentException("Error loading track file: " + e.getMessage());
        }
    }
}