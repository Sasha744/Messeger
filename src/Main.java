import storage.DatabaseManager;
import services.AsyncDeliveryWorker;
import api.ConsoleCLI;

public class Main {
  public static void main(String[] args) {
    DatabaseManager.initializeTables();

    Thread deliveryThread = new Thread(new AsyncDeliveryWorker());
    deliveryThread.setDaemon(true);
    deliveryThread.start();

    ConsoleCLI cli = new ConsoleCLI();
    cli.start();
  }
}