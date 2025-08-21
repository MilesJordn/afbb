package com.example.demo.dto;

import org.springframework.web.multipart.MultipartFile;

public class DocumentUploadRequest {
    private MultipartFile file;

    public DocumentUploadRequest() {}

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }
}
