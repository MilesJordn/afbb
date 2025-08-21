package com.example.demo.dto;

public class DocumentVerifyResponse {
    private boolean valid;
    private String storedHash;
    private String currentHash;
    private boolean isSigned ;
    private boolean signatureValid;
    private String signerUsername;

    // Constructors
    public DocumentVerifyResponse() {}

    public DocumentVerifyResponse(boolean valid, String storedHash, String currentHash) {
        this.valid = valid;
        this.storedHash = storedHash;
        this.currentHash = currentHash;
        this.isSigned = false;
        this.signatureValid = false;
    }

    public DocumentVerifyResponse(boolean valid, String storedHash, String currentHash, 
                                boolean isSigned, boolean signatureValid, String signerUsername) {
        this.valid = valid;
        this.storedHash = storedHash;
        this.currentHash = currentHash;
        this.isSigned = isSigned;
        this.signatureValid = signatureValid;
        this.signerUsername = signerUsername;
    }

    // Getters and Setters
    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getStoredHash() {
        return storedHash;
    }

    public void setStoredHash(String storedHash) {
        this.storedHash = storedHash;
    }

    public String getCurrentHash() {
        return currentHash;
    }

    public void setCurrentHash(String currentHash) {
        this.currentHash = currentHash;
    }

    public boolean isSigned() {
        return isSigned;
    }

    public void setSigned(boolean signed) {
        isSigned = signed;
    }

    public boolean isSignatureValid() {
        return signatureValid;
    }

    public void setSignatureValid(boolean signatureValid) {
        this.signatureValid = signatureValid;
    }

    public String getSignerUsername() {
        return signerUsername;
    }

    public void setSignerUsername(String signerUsername) {
        this.signerUsername = signerUsername;
    }
}