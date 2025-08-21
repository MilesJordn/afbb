package com.example.demo.controller;

import com.example.demo.model.Document;
import com.example.demo.service.DocumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * Upload a document (public endpoint – no JWT required)
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            // since no auth, default values
            Document savedDoc = documentService.uploadDocument(file, "anonymous", null);
            return ResponseEntity.ok(savedDoc);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Failed to upload file: " + e.getMessage());
        }
    }

    /**
     * Get all uploaded documents
     */
    @GetMapping
    public ResponseEntity<List<Document>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    /**
     * Get a document by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocument(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getDocument(id));
    }

    /**
     * Sign a document (simulate digital signing)
     */
    @PostMapping("/{id}/sign")
    public ResponseEntity<Document> signDocument(@PathVariable Long id,
                                                 @RequestParam String signerUsername) {
        return ResponseEntity.ok(documentService.signDocument(id, signerUsername));
    }
}
