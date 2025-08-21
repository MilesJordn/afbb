package com.example.demo.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String filename;

    @Column(name = "original_filename")
    private String originalFilename;

    @Column(nullable = false)
    private String path;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "sha256_hash")
    private String sha256Hash;

    @Column(name = "is_signed", nullable = false)
    private boolean signed = false; // Default false to prevent NOT NULL errors

    @Column(name = "uploader_id")
    private Long uploaderId;

    @Column(name = "uploader_username")
    private String uploaderUsername;

    @Column(name = "signer_username")
    private String signerUsername;

    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt = Instant.now();

    @Column(name = "signed_at")
    private Instant signedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;

    // Constructors
    public Document() {
        // Default timestamps
        this.uploadedAt = Instant.now();
        this.createdAt = Instant.now();
    }

    public Document(String filename, String path) {
        this();
        this.filename = filename;
        this.path = path;
    }

    // JPA lifecycle method to update timestamp automatically
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    // ---------------- Getters and Setters ----------------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public String getSha256Hash() { return sha256Hash; }
    public void setSha256Hash(String sha256Hash) { this.sha256Hash = sha256Hash; }

    public boolean isSigned() { return signed; }
    public void setSigned(boolean signed) { this.signed = signed; }

    public Long getUploaderId() { return uploaderId; }
    public void setUploaderId(Long uploaderId) { this.uploaderId = uploaderId; }

    public String getUploaderUsername() { return uploaderUsername; }
    public void setUploaderUsername(String uploaderUsername) { this.uploaderUsername = uploaderUsername; }

    public String getSignerUsername() { return signerUsername; }
    public void setSignerUsername(String signerUsername) { this.signerUsername = signerUsername; }

    public Instant getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(Instant uploadedAt) { this.uploadedAt = uploadedAt; }

    public Instant getSignedAt() { return signedAt; }
    public void setSignedAt(Instant signedAt) { this.signedAt = signedAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    // ---------------- Helper Methods ----------------
    public boolean isSignedBy(String username) {
        return signed && signerUsername != null && signerUsername.equals(username);
    }

    public boolean isUploadedBy(String username) {
        return uploaderUsername != null && uploaderUsername.equals(username);
    }

    public String getFileSizeFormatted() {
        if (fileSize == null) return "Unknown";
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024 * 1024));
    }

    @Override
    public String toString() {
        return "Document{" +
                "id=" + id +
                ", filename='" + filename + '\'' +
                ", originalFilename='" + originalFilename + '\'' +
                ", fileSize=" + fileSize +
                ", contentType='" + contentType + '\'' +
                ", signed=" + signed +
                ", uploaderUsername='" + uploaderUsername + '\'' +
                ", signerUsername='" + signerUsername + '\'' +
                ", uploadedAt=" + uploadedAt +
                ", signedAt=" + signedAt +
                '}';
    }
}
