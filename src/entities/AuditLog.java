package entities;

import java.time.LocalDateTime;

public class AuditLog {
    private String auditId;
    private String messageId;
    private String action;
    private String oldContent;
    private LocalDateTime timestamp;

    public AuditLog(String auditId, String messageId, String action, String oldContent) {
        this.auditId = auditId;
        this.messageId = messageId;
        this.action = action;
        this.oldContent = oldContent;
        this.timestamp = LocalDateTime.now();
    }


    public String getAuditId() { return auditId; }
    public String getMessageId() { return messageId; }
    public String getAction() { return action; }
    public String getOldContent() { return oldContent; }
    public LocalDateTime getTimestamp() { return timestamp; }
}