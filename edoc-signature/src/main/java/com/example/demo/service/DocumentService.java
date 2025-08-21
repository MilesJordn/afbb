package com.example.demo.service;

import com.example.demo.model.Document;
import com.example.demo.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.time.Instant;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;

    // folder for saving uploaded files
    private final String uploadDir = "uploads";

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;

        // create folder if not exists
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }
    }

    /**
     * Uploads a file and saves document metadata in DB
     */
    public Document uploadDocument(MultipartFile file, String uploaderUsername, Long uploaderId) throws IOException {
        // generate unique filename
        String uniqueName = System.currentTimeMillis() + "-" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, uniqueName);

        // save physical file
        Files.copy(file.getInputStream(), filePath);

        // calculate hash (SHA-256)
        String sha256Hash = calculateSha256(file.getBytes());

        // build document entity
        Document document = new Document();
        document.setFilename(uniqueName);
        document.setOriginalFilename(file.getOriginalFilename());
        document.setPath(filePath.toString());
        document.setContentType(file.getContentType());
        document.setFileSize(file.getSize());
        document.setSha256Hash(sha256Hash);
        document.setUploadedAt(Instant.now());
        document.setUpdatedAt(Instant.now());
        document.setCreatedAt(Instant.now());
        document.setUploaderUsername(uploaderUsername);
        document.setUploaderId(uploaderId);

        // default: not signed
        document.setSigned(false);

        return documentRepository.save(document);
    }

    /**
     * List all uploaded documents
     */
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    /**
     * Fetch a single document
     */
    public Document getDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found with id " + id));
    }

    /**
     * Mark a document as signed
     */
    public Document signDocument(Long id, String signerUsername) {
        Document document = getDocument(id);
        document.setSigned(true);
        document.setSignerUsername(signerUsername);
        document.setSignedAt(Instant.now());
        document.setUpdatedAt(Instant.now());
        return documentRepository.save(document);
    }

    // helper: compute SHA-256
    private String calculateSha256(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to compute SHA-256", e);
        }
    }
}
