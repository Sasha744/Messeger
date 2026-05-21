package entities;

import java.time.LocalDateTime;

public class AuditLog {
    private String auditId;
    private String messageId;
    private String action; // "EDIT", "DELETE_FOR_ME", "DELETE_FOR_EVERYONE"
    private String oldContent;
    private LocalDateTime timestamp; // Используем современный тип времени

    // Конструктор принимает ровно 4 текстовых аргумента, которые ты передаешь в MessagingService
    public AuditLog(String auditId, String messageId, String action, String oldContent) {
        this.auditId = auditId;
        this.messageId = messageId;
        this.action = action;
        this.oldContent = oldContent;
        this.timestamp = LocalDateTime.now(); // Время события генерируется само в момент создания!
    }

    // Геттеры (необходимы для AuditRepository, чтобы сохранять данные в SQLite)
    public String getAuditId() { return auditId; }
    public String getMessageId() { return messageId; }
    public String getAction() { return action; }
    public String getOldContent() { return oldContent; }
    public LocalDateTime getTimestamp() { return timestamp; }
}