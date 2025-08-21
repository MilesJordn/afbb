package com.example.demo.controller;

import com.example.demo.service.SignatureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/signature")
public class SignatureController {

    private final SignatureService signatureService;

    public SignatureController(SignatureService signatureService) {
        this.signatureService = signatureService;
    }

    // ✅ Endpoint to sign a file
    @PostMapping("/sign")
    public ResponseEntity<Map<String, String>> signDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("signer") String signer) throws Exception {

        // Save the uploaded file to a temporary location
        Path tempFile = Files.createTempFile("upload-", "-" + file.getOriginalFilename());
        Files.write(tempFile, file.getBytes());

        // Define output signed file path
        Path signedFile = Files.createTempFile("signed-", "-" + file.getOriginalFilename());

        // Sign the file
        String fileHash = signatureService.signFile(tempFile, signedFile, signer);

        Map<String, String> response = new HashMap<>();
        response.put("signedFilePath", signedFile.toString());
        response.put("sha256", fileHash);
        response.put("signer", signer);

        return ResponseEntity.ok(response);
    }

    // ✅ Endpoint to verify a signed file
    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("expectedSigner") String expectedSigner) throws Exception {

        // Save the uploaded signed file to a temporary location
        Path tempFile = Files.createTempFile("verify-", "-" + file.getOriginalFilename());
        Files.write(tempFile, file.getBytes());

        boolean isValid = signatureService.verifySignature(tempFile, expectedSigner);

        Map<String, Object> response = new HashMap<>();
        response.put("signedFilePath", tempFile.toString());
        response.put("expectedSigner", expectedSigner);
        response.put("valid", isValid);

        return ResponseEntity.ok(response);
    }
}
