package fr.cgi.learninghub.flashquizz.model;


import org.jboss.resteasy.reactive.multipart.FileUpload;

public class FileMetadata {
    private String fileId;
    private String filename;
    private long fileSize;
    private String contentType;

    public FileMetadata(String fileId, String filename, long fileSize, String contentType, long lastModifiedDate) {
        this.fileId = fileId;
        this.filename = filename;
        this.fileSize = fileSize;
        this.contentType = contentType;
    }

    public FileMetadata(FileUpload file) {
        if (file != null) {
            this.fileId = file.uploadedFile().getFileName().toString();
            this.filename = file.fileName();
            this.fileSize = file.size();
            this.contentType = file.contentType();
        } else {
            this.fileId = null;
            this.filename = null;
            this.fileSize = 0L;
            this.contentType = null;
        }
    }

    public String getFileId() {
        return fileId;
    }

    public FileMetadata setFileId(String fileId) {
        this.fileId = fileId;
        return this;
    }

    public String getFilename() {
        return filename;
    }

    public FileMetadata setFilename(String filename) {
        this.filename = filename;
        return this;
    }

    public long getFileSize() {
        return fileSize;
    }

    public FileMetadata setFileSize(long fileSize) {
        this.fileSize = fileSize;
        return this;
    }

    public String getContentType() {
        return contentType;
    }

    public FileMetadata setContentType(String contentType) {
        this.contentType = contentType;
        return this;
    }



}
