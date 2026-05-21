// main/Main.java
import storage.DatabaseManager;
import services.AsyncDeliveryWorker;
import api.ConsoleCLI;

public class Main {
  public static void main(String[] args) {
    // 1. Инициализация БД
    DatabaseManager.initializeTables();

    // 2. Запуск фонового потока доставки
    Thread deliveryThread = new Thread(new AsyncDeliveryWorker());
    deliveryThread.setDaemon(true);
    deliveryThread.start();

    // 3. Запуск интерфейса
    ConsoleCLI cli = new ConsoleCLI();
    cli.start();
  }
}