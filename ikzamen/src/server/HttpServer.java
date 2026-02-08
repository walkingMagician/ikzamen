package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HttpServer {
    private final int port;
    private final String staticDirectory;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private volatile boolean isRunning;

    public HttpServer(int port, String staticDirectory) {
        this.port = port;
        this.staticDirectory = staticDirectory.endsWith("/") ?
                staticDirectory : staticDirectory + "/";
        this.threadPool = Executors.newFixedThreadPool(10);
        this.isRunning = false;
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            isRunning = true;
            System.out.println("Сервер запущен на порту " + port);
            System.out.println("Статические файлы ищутся в директории: " + staticDirectory);

            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                threadPool.execute(new RequestHandler(clientSocket, staticDirectory));
            }

        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        }
    }

    public void stop() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            threadPool.shutdown();
            System.out.println("Сервер остановлен");
        } catch (IOException e) {
            System.err.println("Ошибка при остановке сервера: " + e.getMessage());
        }
    }
}