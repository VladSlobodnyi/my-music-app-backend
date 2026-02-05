package com.example.LabAPI.controller;

import com.example.LabAPI.model.Track;
import com.example.LabAPI.service.CustomUserDetailsService;
import com.example.LabAPI.service.TrackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tracks")
public class TrackController {

    private static final Logger log = LoggerFactory.getLogger(TrackController.class);

    @Autowired 
    private TrackService trackService;

    private Long getAuthenticatedUserId(Authentication authentication) {
        if (authentication.getPrincipal() instanceof CustomUserDetailsService.CustomUserDetails) {
            return ((CustomUserDetailsService.CustomUserDetails) authentication.getPrincipal()).getId();
        }
        throw new RuntimeException("User is not authenticated correctly");
    }

    @GetMapping
    public ResponseEntity<List<Track>> getTracks(Authentication authentication) {
        Long userId = getAuthenticatedUserId(authentication);
        List<Track> tracks = trackService.findTracksByUser(userId);
        log.debug("Retrieved {} tracks for user ID: {}", tracks.size(), userId);
        return ResponseEntity.ok(tracks);
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            Authentication authentication) {
        try {
            Long userId = getAuthenticatedUserId(authentication);
            Track savedTrack = trackService.saveTrack(file, title, userId);
            log.info("Track uploaded successfully: {} by user ID: {}", title, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTrack);
        } catch (IllegalArgumentException e) {
            log.error("Invalid track upload request: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                Map.of("error", e.getMessage())
            );
        } catch (IOException e) {
            log.error("File processing error during track upload", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", "File upload failed. Please try again.")
            );
        } catch (Exception e) {
            log.error("Unexpected error during track upload", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", "An unexpected error occurred")
            );
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication authentication) {
        try {
            Long userId = getAuthenticatedUserId(authentication);
            trackService.deleteTrackSafe(id, userId);
            log.info("Track {} deleted by user ID: {}", id, userId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.warn("Unauthorized track deletion attempt: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Map.of("error", e.getMessage())
            );
        } catch (Exception e) {
            log.error("Error deleting track {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", "Failed to delete track")
            );
        }
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<?> streamTrack(@PathVariable Long id, Authentication authentication) {
        try {
            Long userId = getAuthenticatedUserId(authentication);
            org.springframework.core.io.Resource resource = trackService.loadTrackAsResource(id, userId);
            
            String contentType = "audio/mpeg";
            try {
                contentType = java.nio.file.Files.probeContentType(resource.getFile().toPath());
                if (contentType == null) {
                    contentType = "audio/mpeg";
                }
            } catch (Exception e) {
                log.debug("Could not determine file type, using default audio/mpeg");
            }
            
            long contentLength = resource.contentLength();
            
        
            return ResponseEntity.ok()
                    .header(org.springframework.http.HttpHeaders.CONTENT_TYPE, contentType)
                    .header(org.springframework.http.HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLength))
                    .header(org.springframework.http.HttpHeaders.ACCEPT_RANGES, "bytes")
                    .header(org.springframework.http.HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                    .body(resource);
        } catch (IllegalArgumentException e) {
            log.warn("Track stream attempt failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("error", e.getMessage())
            );
        } catch (Exception e) {
            log.error("Error streaming track {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", "Failed to stream track")
            );
        }
    }
}