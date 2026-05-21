package api;

import entities.Message;
import entities.User;
import services.MessagingService;
import storage.UserRepository;
import storage.MessageRepository;

import java.util.Scanner;

public class ConsoleCLI {
    private MessagingService messagingService = new MessagingService();
    private UserRepository userRepo = new UserRepository();
    private Scanner scanner = new Scanner(System.in);

    public void start() {
        System.out.println("=== Минималистичный Мессенджер Инициализирован ===");

        while (true) {
            System.out.println("\n--- ГЛАВНОЕ МЕНЮ ---");
            System.out.println("1. Создать/зарегистрировать пользователя");
            System.out.println("2. Изменить статус пользователя (Онлайн / Офлайн)");
            System.out.println("3. Отправить сообщение");
            System.out.println("4. Редактировать сообщение");
            System.out.println("5. Удалить сообщение");
            System.out.println("6. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        System.out.print("Введите уникальный ID пользователя: ");
                        String uId = scanner.nextLine();
                        System.out.print("Введите имя (username): ");
                        String uName = scanner.nextLine();
                        userRepo.save(new User(uId, uName));
                        System.out.println("Пользователь успешно зарегистрирован (по умолчанию Офлайн).");
                        break;

                    case "2":
                        System.out.print("Введите ID пользователя: ");
                        String statusUserId = scanner.nextLine();
                        if (!userRepo.userExists(statusUserId)) {
                            System.out.println("Ошибка: Пользователь не существует!");
                            break;
                        }
                        System.out.print("Сделать онлайн? (yes/no): ");
                        boolean isOnline = scanner.nextLine().equalsIgnoreCase("yes");
                        userRepo.setOnlineStatus(statusUserId, isOnline);
                        System.out.println("Статус успешно обновлен.");
                        break;

                    case "3":
                        System.out.print("Ваш ID (Отправитель): ");
                        String sender = scanner.nextLine();
                        System.out.print("ID Получателя: ");
                        String receiver = scanner.nextLine();
                        System.out.print("Текст сообщения: ");
                        String content = scanner.nextLine();

                        messagingService.sendMessage(sender, receiver, content);
                        break;

                    case "4":
                        System.out.print("ID сообщения для редактирования: ");
                        String msgId = scanner.nextLine();
                        System.out.print("Ваш ID (только автор может редактировать): ");
                        String editSender = scanner.nextLine();
                        System.out.print("Новый текст: ");
                        String newContent = scanner.nextLine();

                        messagingService.editMessage(msgId, editSender, newContent);
                        System.out.println("Сообщение успешно изменено. Старая версия сохранена в Аудит!");
                        break;

                    case "5":
                        System.out.print("ID сообщения для удаления: ");
                        String deleteMsgId = scanner.nextLine();
                        System.out.print("Ваш ID: ");
                        String deleteUserId = scanner.nextLine();
                        System.out.print("Удалить для всех? (yes - для всех, no - только для меня): ");
                        boolean forEveryone = scanner.nextLine().equalsIgnoreCase("yes");

                        messagingService.deleteMessage(deleteMsgId, deleteUserId, forEveryone);
                        break;

                    case "6":
                        System.out.println("Завершение работы программы.");
                        return;

                    default:
                        System.out.println("Неверный пункт меню. Попробуйте еще раз.");
                }
            } catch (Exception e) {
                System.err.println("Ошибка выполнения: " + e.getMessage());
            }
        }
    }
}