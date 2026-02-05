package com.example.LabAPI.repository;

import com.example.LabAPI.model.Track;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrackRepository extends JpaRepository<Track, Long> {
    
    /**
     * Find all tracks belonging to a specific user
     * @param userId the user ID to search for
     * @return List of tracks
     */
    List<Track> findByUserId(Long userId);
    
    /**
     * Find tracks by user ID ordered by creation date (newest first)
     * @param userId the user ID to search for
     * @return List of tracks ordered by creation date descending
     */
    List<Track> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * Find a track by ID and user ID (for authorization checks)
     * @param id the track ID
     * @param userId the user ID
     * @return Optional containing the track if found
     */
    Optional<Track> findByIdAndUserId(Long id, Long userId);
    
    /**
     * Search tracks by title (case-insensitive) for a specific user
     * @param userId the user ID
     * @param title the title to search for
     * @return List of matching tracks
     */
    @Query("SELECT t FROM Track t WHERE t.userId = :userId AND LOWER(t.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Track> searchByTitleForUser(@Param("userId") Long userId, @Param("title") String title);
    
    /**
     * Count tracks for a specific user
     * @param userId the user ID
     * @return number of tracks
     */
    long countByUserId(Long userId);
    
    /**
     * Delete all tracks for a specific user
     * @param userId the user ID
     */
    void deleteByUserId(Long userId);
}