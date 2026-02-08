import server.HttpServer;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        int port = 8085;
        String staticDirectory = "./static/";

        File dir = new File(staticDirectory);
        if (!dir.exists()) {
            if (dir.mkdirs()) {
                System.out.println("Создана директория: " + staticDirectory);
                System.out.println("Поместите файлы в эту директорию:");
                System.out.println("  • index.html");
                System.out.println("  • style.css");
                System.out.println("  • example.txt");
                System.out.println("  • about.html");
                System.out.println("  • изображения (.jpg, .png)");
            } else {
                System.err.println("Не удалось создать директорию: " + staticDirectory);
                return;
            }
        }

        HttpServer server = new HttpServer(port, staticDirectory);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nЗавершение работы сервера...");
            server.stop();
        }));

        System.out.println("\nСервер запущен!");
        System.out.println("Адрес: http://localhost:" + port + "/");
        System.out.println("Статические файлы: " + staticDirectory);
        System.out.println("\nДоступные файлы:");
        listFiles(staticDirectory);
        System.out.println("\nДля остановки нажмите Ctrl+C");

        server.start();
    }

    private static void listFiles(String directory) {
        File dir = new File(directory);
        File[] files = dir.listFiles();

        if (files != null && files.length > 0) {
            for (File file : files) {
                if (file.isFile()) {
                    System.out.println("  • " + file.getName());
                }
            }
        } else {
            System.out.println("  (директория пуста)");
        }
    }
}