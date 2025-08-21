package com.example.demo.service;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Service;

import java.nio.file.*;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class SignatureService {
    
    private final Map<String, KeyPair> userKeyPairs = new HashMap<>();
    
    static {
        // Add BouncyCastle provider
        if (Security.getProvider("BC") == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    /**
     * Sign a file with RSA digital signature
     * @param inputFile Original file path
     * @param signedFile Output signed file path
     * @param signer Username of the signer
     * @return SHA-256 hash of the signed document
     */
    
    public String signFile(Path inputFile, Path signedFile, String signer) throws Exception {
        // Get or generate key pair for user
        KeyPair keyPair = getOrCreateKeyPair(signer);
        
        // Read original file content
        byte[] originalContent = Files.readAllBytes(inputFile);
        
        // Create digital signature
        Signature signature = Signature.getInstance("SHA256withRSA", "BC");
        signature.initSign(keyPair.getPrivate());
        signature.update(originalContent);
        byte[] digitalSignature = signature.sign();
        
        // Create signed document metadata
        String signatureMetadata = createSignatureMetadata(signer, digitalSignature, keyPair.getPublic());
        
        // Write signed file (original content + signature metadata)
        Files.copy(inputFile, signedFile, StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(signedFile, signatureMetadata, StandardOpenOption.APPEND);
        
        // Return SHA-256 hash of the complete signed file
        return computeSha256(signedFile);
    }

    /**
     * Compute SHA-256 hash of a file
     * @param file File path
     * @return Hexadecimal SHA-256 hash
     */
    public String computeSha256(Path file) throws Exception {
        byte[] data = Files.readAllBytes(file);
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Verify digital signature of a signed document
     * @param signedFile Path to signed file
     * @param expectedSigner Expected signer username
     * @return true if signature is valid, false otherwise
     */
    public boolean verifySignature(Path signedFile, String expectedSigner) throws Exception {
        try {
            // Read file content
            String fileContent = Files.readString(signedFile);
            
            // Extract signature metadata
            String signatureMarker = "\n\n-- DIGITAL SIGNATURE --";
            int signatureIndex = fileContent.lastIndexOf(signatureMarker);
            if (signatureIndex == -1) {
                return false; // No signature found
            }
            
            // Split original content and signature metadata
            byte[] originalContent = fileContent.substring(0, signatureIndex).getBytes();
            String signatureMetadata = fileContent.substring(signatureIndex);
            
            // Parse signature metadata
            SignatureInfo sigInfo = parseSignatureMetadata(signatureMetadata);
            if (sigInfo == null || !expectedSigner.equals(sigInfo.signer)) {
                return false;
            }
            
            // Verify digital signature
            Signature signature = Signature.getInstance("SHA256withRSA", "BC");
            signature.initVerify(sigInfo.publicKey);
            signature.update(originalContent);
            
            return signature.verify(sigInfo.digitalSignature);
            
        } catch (Exception e) {
            System.err.println("Signature verification failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get or create RSA key pair for a user
     */
    private KeyPair getOrCreateKeyPair(String username) throws Exception {
        if (!userKeyPairs.containsKey(username)) {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA", "BC");
            keyGen.initialize(2048, new SecureRandom());
            KeyPair keyPair = keyGen.generateKeyPair();
            userKeyPairs.put(username, keyPair);
        }
        return userKeyPairs.get(username);
    }

    /**
     * Create signature metadata to append to signed document
     */
    private String createSignatureMetadata(String signer, byte[] digitalSignature, PublicKey publicKey) {
        String timestamp = java.time.Instant.now().toString();
        String signatureB64 = Base64.getEncoder().encodeToString(digitalSignature);
        String publicKeyB64 = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        
        return "\n\n-- DIGITAL SIGNATURE --" +
               "\nSigner: " + signer +
               "\nTimestamp: " + timestamp +
               "\nSignature: " + signatureB64 +
               "\nPublicKey: " + publicKeyB64 +
               "\nAlgorithm: SHA256withRSA" +
               "\n-- END SIGNATURE --";
    }

    /**
     * Parse signature metadata from signed document
     */
    private SignatureInfo parseSignatureMetadata(String metadata) {
        try {
            String[] lines = metadata.split("\n");
            String signer = null, signatureB64 = null, publicKeyB64 = null;
            
            for (String line : lines) {
                if (line.startsWith("Signer: ")) {
                    signer = line.substring(8);
                } else if (line.startsWith("Signature: ")) {
                    signatureB64 = line.substring(11);
                } else if (line.startsWith("PublicKey: ")) {
                    publicKeyB64 = line.substring(11);
                }
            }
            
            if (signer == null || signatureB64 == null || publicKeyB64 == null) {
                return null;
            }
            
            byte[] digitalSignature = Base64.getDecoder().decode(signatureB64);
            byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyB64);
            
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PublicKey publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(publicKeyBytes));
            
            return new SignatureInfo(signer, digitalSignature, publicKey);
            
        } catch (Exception e) {
            System.err.println("Failed to parse signature metadata: " + e.getMessage());
            return null;
        }
    }

    /**
     * Get public key for a user (for verification by others)
     */
    public PublicKey getUserPublicKey(String username) throws Exception {
        KeyPair keyPair = getOrCreateKeyPair(username);
        return keyPair.getPublic();
    }

    /**
     * Helper class to hold signature information
     */
    private static class SignatureInfo {
        final String signer;
        final byte[] digitalSignature;
        final PublicKey publicKey;
        
        SignatureInfo(String signer, byte[] digitalSignature, PublicKey publicKey) {
            this.signer = signer;
            this.digitalSignature = digitalSignature;
            this.publicKey = publicKey;
        }
    }
}