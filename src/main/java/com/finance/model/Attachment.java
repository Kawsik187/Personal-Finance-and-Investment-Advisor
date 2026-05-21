package com.finance.model;

import java.time.LocalDate;

public class Attachment {
    private int attachmentId;
    private int userId;
    private String refType;
    private int refId;
    private String filePath;
    private String fileName;
    private LocalDate uploadDate;

    public Attachment() {}

    public Attachment(int attachmentId, int userId, String refType, int refId, String filePath, String fileName, LocalDate uploadDate) {
        this.attachmentId = attachmentId;
        this.userId = userId;
        this.refType = refType;
        this.refId = refId;
        this.filePath = filePath;
        this.fileName = fileName;
        this.uploadDate = uploadDate;
    }

    public int getAttachmentId() { return attachmentId; }
    public void setAttachmentId(int attachmentId) { this.attachmentId = attachmentId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getRefType() { return refType; }
    public void setRefType(String refType) { this.refType = refType; }

    public int getRefId() { return refId; }
    public void setRefId(int refId) { this.refId = refId; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public LocalDate getUploadDate() { return uploadDate; }
    public void setUploadDate(LocalDate uploadDate) { this.uploadDate = uploadDate; }
}
