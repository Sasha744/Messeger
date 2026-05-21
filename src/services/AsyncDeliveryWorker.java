package services;


import storage.MessageRepository;
import storage.UserRepository;


import entities.Message;
import entities.MessageStatus;

public class AsyncDeliveryWorker implements Runnable {
    private MessageRepository messageRepo = new MessageRepository();
    private UserRepository userRepo = new UserRepository();

    @Override
    public void run() {
        while (true) {
            try {

                var pendingMessages = messageRepo.findByStatus(MessageStatus.SENT.name());
                for (Message msg : pendingMessages) {
                    if (userRepo.isUserOnline(msg.getReceiverId())) {
                        msg.setStatus(MessageStatus.DELIVERED);
                        messageRepo.update(msg);
                        System.out.println("\n[Асинхронный воркер] Сообщение " + msg.getMessageId() + " доставлено.");
                    }
                }
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {

            }
        }
    }
}