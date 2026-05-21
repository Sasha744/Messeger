package services;

// 1. Импортируем сущности (обрати внимание на правильное имя пакета entities)
import entities.Message;
import entities.AuditLog;

// 2. Импортируем репозитории из папки storage
import storage.MessageRepository;
import storage.AuditRepository;
import storage.UserRepository;

// 3. Импортируем кастомные ошибки (сверяемся с твоим именем папки Exceptions)
import Exceptions.InvalidMessageException;
import Exceptions.UserNotFoundException;

import java.util.UUID;

public class MessagingService {
    private MessageRepository messageRepo = new MessageRepository();
    private AuditRepository auditRepo = new AuditRepository();
    private UserRepository userRepo = new UserRepository();

    // Отправка сообщения
    public void sendMessage(String senderId, String receiverId, String content) throws Exception {
        if (content == null || content.trim().isEmpty()) {
            throw new InvalidMessageException("Сообщение не может быть пустым.");
        }
        if (!userRepo.userExists(senderId) || !userRepo.userExists(receiverId)) {
            throw new UserNotFoundException("Отправитель или получатель не найден.");
        }

        // Создаем сообщение с уникальным UUID
        Message msg = new Message(UUID.randomUUID().toString(), senderId, receiverId, content);
        messageRepo.save(msg);
        System.out.println("Сообщение отправлено (статус: SENT). ID: " + msg.getMessageId());
    }

    // Редактирование сообщения (с сохранением истории в журнал аудита)
    public void editMessage(String messageId, String senderId, String newContent) throws Exception {
        Message msg = messageRepo.findById(messageId);
        if (msg == null || !msg.getSenderId().equals(senderId)) {
            throw new InvalidMessageException("Нет прав на редактирование или сообщение не найдено.");
        }
        if (newContent == null || newContent.trim().isEmpty()) {
            throw new InvalidMessageException("Новый текст не может быть пустым.");
        }

        // ЖУРНАЛ АУДИТА: Логируем старое состояние ДО изменения (Неизменяемый лог)
        AuditLog audit = new AuditLog(UUID.randomUUID().toString(), messageId, "EDIT", msg.getContent());
        auditRepo.save(audit);

        // Обновляем текущее сообщение
        msg.setContent(newContent);
        msg.setEdited(true);
        messageRepo.update(msg);
    }

    // Удаление сообщений: "для меня" vs "для всех"
    public void deleteMessage(String messageId, String userId, boolean forEveryone) throws Exception {
        Message msg = messageRepo.findById(messageId);
        if (msg == null) {
            throw new InvalidMessageException("Сообщение не найдено.");
        }

        if (forEveryone) {
            // Удалить для всех может только автор сообщения
            if (!msg.getSenderId().equals(userId)) {
                throw new InvalidMessageException("Удалять сообщение для всех может только его отправитель.");
            }

            // Записываем действие в аудит перед тем как стереть текст
            auditRepo.save(new AuditLog(UUID.randomUUID().toString(), messageId, "DELETE_FOR_EVERYONE", msg.getContent()));

            msg.setDeletedForEveryone(true);
            msg.setContent("[Сообщение удалено для всех]");
        } else {
            // Удаление "для меня" — просто ставим флаг скрытия у того, кто удаляет
            if (msg.getSenderId().equals(userId)) {
                msg.setDeletedForSender(true);
            }
            // (При желании сюда можно добавить флаг deletedForReceiver, если удаляет получатель)

            auditRepo.save(new AuditLog(UUID.randomUUID().toString(), messageId, "DELETE_FOR_ME", null));
        }

        messageRepo.update(msg);
        System.out.println("Сообщение успешно удалено.");
    }
}