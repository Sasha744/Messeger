package services;

import entities.Message;
import entities.AuditLog;


import storage.MessageRepository;
import storage.AuditRepository;
import storage.UserRepository;


import Exceptions.InvalidMessageException;
import Exceptions.UserNotFoundException;

import java.util.UUID;

public class MessagingService {
    private MessageRepository messageRepo = new MessageRepository();
    private AuditRepository auditRepo = new AuditRepository();
    private UserRepository userRepo = new UserRepository();


    public void sendMessage(String senderId, String receiverId, String content) throws Exception {
        if (content == null || content.trim().isEmpty()) {
            throw new InvalidMessageException("Сообщение не может быть пустым.");
        }
        if (!userRepo.userExists(senderId) || !userRepo.userExists(receiverId)) {
            throw new UserNotFoundException("Отправитель или получатель не найден.");
        }


        Message msg = new Message(UUID.randomUUID().toString(), senderId, receiverId, content);
        messageRepo.save(msg);
        System.out.println("Сообщение отправлено (статус: SENT). ID: " + msg.getMessageId());
    }


    public void editMessage(String messageId, String senderId, String newContent) throws Exception {
        Message msg = messageRepo.findById(messageId);
        if (msg == null || !msg.getSenderId().equals(senderId)) {
            throw new InvalidMessageException("Нет прав на редактирование или сообщение не найдено.");
        }
        if (newContent == null || newContent.trim().isEmpty()) {
            throw new InvalidMessageException("Новый текст не может быть пустым.");
        }


        AuditLog audit = new AuditLog(UUID.randomUUID().toString(), messageId, "EDIT", msg.getContent());
        auditRepo.save(audit);


        msg.setContent(newContent);
        msg.setEdited(true);
        messageRepo.update(msg);
    }


    public void deleteMessage(String messageId, String userId, boolean forEveryone) throws Exception {
        Message msg = messageRepo.findById(messageId);
        if (msg == null) {
            throw new InvalidMessageException("Сообщение не найдено.");
        }

        if (forEveryone) {

            if (!msg.getSenderId().equals(userId)) {
                throw new InvalidMessageException("Удалять сообщение для всех может только его отправитель.");
            }


            auditRepo.save(new AuditLog(UUID.randomUUID().toString(), messageId, "DELETE_FOR_EVERYONE", msg.getContent()));

            msg.setDeletedForEveryone(true);
            msg.setContent("[Сообщение удалено для всех]");
        } else {

            if (msg.getSenderId().equals(userId)) {
                msg.setDeletedForSender(true);
            }


            auditRepo.save(new AuditLog(UUID.randomUUID().toString(), messageId, "DELETE_FOR_ME", null));
        }

        messageRepo.update(msg);
        System.out.println("Сообщение успешно удалено.");
    }
}