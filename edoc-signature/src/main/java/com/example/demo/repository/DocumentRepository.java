package com.example.demo.repository;

import com.example.demo.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    /**
     * Find documents by uploader username
     * @param uploaderUsername Username of the uploader
     * @return List of documents uploaded by the user
     */
    List<Document> findByUploaderUsername(String uploaderUsername);

    /**
     * Find documents by uploader ID
     * @param uploaderId ID of the uploader
     * @return List of documents uploaded by the user
     */
    List<Document> findByUploaderId(Long uploaderId);

    /**
     * Find signed documents only
     * @return List of all signed documents
     */
    List<Document> findBySignedTrue();

    /**
     * Find unsigned documents only
     * @return List of all unsigned documents
     */
    List<Document> findBySignedFalse();

    /**
     * Find documents signed by a specific user
     * @param signerUsername Username of the signer
     * @return List of documents signed by the user
     */
    List<Document> findBySignerUsername(String signerUsername);

    /**
     * Find documents by filename (case-insensitive)
     * @param filename Filename to search for
     * @return List of documents matching the filename
     */
    List<Document> findByFilenameContainingIgnoreCase(String filename);

    /**
     * Find documents by original filename (case-insensitive)
     * @param originalFilename Original filename to search for
     * @return List of documents matching the original filename
     */
    List<Document> findByOriginalFilenameContainingIgnoreCase(String originalFilename);

    /**
     * Find documents by content type
     * @param contentType MIME type of the document
     * @return List of documents with matching content type
     */
    List<Document> findByContentType(String contentType);

    /**
     * Find documents uploaded after a specific date
     * @param uploadedAt The date threshold
     * @return List of documents uploaded after the specified date
     */
    List<Document> findByUploadedAtAfter(Instant uploadedAt);

    /**
     * Find documents uploaded before a specific date
     * @param uploadedAt The date threshold
     * @return List of documents uploaded before the specified date
     */
    List<Document> findByUploadedAtBefore(Instant uploadedAt);

    /**
     * Find documents uploaded between two dates
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return List of documents uploaded within the date range
     */
    List<Document> findByUploadedAtBetween(Instant startDate, Instant endDate);

    /**
     * Find documents signed after a specific date
     * @param signedAt The date threshold
     * @return List of documents signed after the specified date
     */
    List<Document> findBySignedAtAfter(Instant signedAt);

    /**
     * Find documents by file size greater than specified value
     * @param fileSize Minimum file size in bytes
     * @return List of documents larger than the specified size
     */
    List<Document> findByFileSizeGreaterThan(Long fileSize);

    /**
     * Find documents by file size less than specified value
     * @param fileSize Maximum file size in bytes
     * @return List of documents smaller than the specified size
     */
    List<Document> findByFileSizeLessThan(Long fileSize);

    /**
     * Find documents by SHA256 hash
     * @param sha256Hash The hash to search for
     * @return Optional document with matching hash
     */
    Optional<Document> findBySha256Hash(String sha256Hash);

    /**
     * Check if a document exists by filename
     * @param filename Filename to check
     * @return true if document exists, false otherwise
     */
    boolean existsByFilename(String filename);

    /**
     * Check if a document exists by SHA256 hash
     * @param sha256Hash Hash to check
     * @return true if document with hash exists, false otherwise
     */
    boolean existsBySha256Hash(String sha256Hash);

    /**
     * Count documents uploaded by a user
     * @param uploaderUsername Username of the uploader
     * @return Number of documents uploaded by the user
     */
    long countByUploaderUsername(String uploaderUsername);

    /**
     * Count signed documents
     * @return Number of signed documents
     */
    long countBySignedTrue();

    /**
     * Count unsigned documents
     * @return Number of unsigned documents
     */
    long countBySignedFalse();

    /**
     * Find documents with custom query - by uploader and signed status
     * @param uploaderUsername Username of the uploader
     * @param signed Whether document is signed
     * @return List of documents matching criteria
     */
    @Query("SELECT d FROM Document d WHERE d.uploaderUsername = :uploaderUsername AND d.signed = :signed")
    List<Document> findByUploaderAndSignedStatus(@Param("uploaderUsername") String uploaderUsername, 
                                                @Param("signed") boolean signed);

    /**
     * Find documents with custom query - search in filename and original filename
     * @param searchTerm Search term
     * @return List of documents matching the search term
     */
    @Query("SELECT d FROM Document d WHERE " +
           "LOWER(d.filename) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(d.originalFilename) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Document> searchByFilename(@Param("searchTerm") String searchTerm);

    /**
     * Find recent documents (last N days)
     * @param daysAgo Number of days to look back
     * @return List of recent documents
     */
    @Query("SELECT d FROM Document d WHERE d.uploadedAt >= :cutoffDate ORDER BY d.uploadedAt DESC")
    List<Document> findRecentDocuments(@Param("cutoffDate") Instant cutoffDate);

    /**
     * Find documents by multiple criteria
     * @param uploaderUsername Username of uploader (can be null)
     * @param contentType Content type (can be null)
     * @param signed Signed status (can be null)
     * @return List of documents matching the criteria
     */
    @Query("SELECT d FROM Document d WHERE " +
           "(:uploaderUsername IS NULL OR d.uploaderUsername = :uploaderUsername) AND " +
           "(:contentType IS NULL OR d.contentType = :contentType) AND " +
           "(:signed IS NULL OR d.signed = :signed)")
    List<Document> findByCriteria(@Param("uploaderUsername") String uploaderUsername,
                                @Param("contentType") String contentType,
                                @Param("signed") Boolean signed);

    /**
     * Get document statistics
     * @return Custom projection with document statistics
     */
    @Query("SELECT " +
           "COUNT(d) as totalDocuments, " +
           "COUNT(CASE WHEN d.signed = true THEN 1 END) as signedDocuments, " +
           "COUNT(CASE WHEN d.signed = false THEN 1 END) as unsignedDocuments, " +
           "AVG(d.fileSize) as averageFileSize, " +
           "MAX(d.fileSize) as maxFileSize, " +
           "MIN(d.fileSize) as minFileSize " +
           "FROM Document d")
    DocumentStatistics getDocumentStatistics();

    /**
     * Interface for document statistics projection
     */
    interface DocumentStatistics {
        Long getTotalDocuments();
        Long getSignedDocuments();
        Long getUnsignedDocuments();
        Double getAverageFileSize();
        Long getMaxFileSize();
        Long getMinFileSize();
    }

    /**
     * Delete documents uploaded by a specific user
     * @param uploaderUsername Username of the uploader
     * @return Number of deleted documents
     */
    long deleteByUploaderUsername(String uploaderUsername);

    /**
     * Delete documents older than specified date
     * @param cutoffDate Date threshold
     * @return Number of deleted documents
     */
    long deleteByUploadedAtBefore(Instant cutoffDate);

    /**
     * Find top uploaders by document count
     * @param limit Maximum number of results
     * @return List of usernames with their document counts
     */
    @Query("SELECT d.uploaderUsername as username, COUNT(d) as documentCount " +
           "FROM Document d " +
           "WHERE d.uploaderUsername IS NOT NULL " +
           "GROUP BY d.uploaderUsername " +
           "ORDER BY COUNT(d) DESC")
    List<UploaderStats> findTopUploaders(@Param("limit") int limit);

    /**
     * Interface for uploader statistics projection
     */
    interface UploaderStats {
        String getUsername();
        Long getDocumentCount();
    }
}