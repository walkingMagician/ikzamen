package server;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class RequestHandler implements Runnable {
    private final Socket clientSocket;
    private final String staticDirectory;

    public RequestHandler(Socket socket, String staticDirectory) {
        this.clientSocket = socket;
        this.staticDirectory = staticDirectory;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream()));
                OutputStream out = clientSocket.getOutputStream()
        ) {
            String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                return;
            }

            String[] requestParts = requestLine.split(" ");
            if (requestParts.length < 2 || !requestParts[0].equals("GET")) {
                sendError(out, 400, "Bad Request");
                return;
            }

            String requestedFile = requestParts[1];

            if (requestedFile.contains("..")) {
                sendError(out, 403, "Forbidden");
                return;
            }

            if (requestedFile.equals("/")) {
                requestedFile = "/index.html";
            }

            String filePath = staticDirectory + requestedFile;

            if (!FileUtils.fileExists(filePath)) {
                sendError(out, 404, "Not Found");
                return;
            }

            String contentType = FileUtils.getContentType(filePath);

            byte[] fileContent;
            if (FileUtils.isTextFile(filePath)) {
                fileContent = FileUtils.readTextFile(filePath);
            } else {
                fileContent = FileUtils.readFileBytes(filePath);
            }

            sendResponse(out, 200, "OK", contentType, fileContent);

        } catch (IOException e) {
            System.err.println("Ошибка обработки запроса: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Ошибка закрытия сокета: " + e.getMessage());
            }
        }
    }

    private void sendResponse(OutputStream out, int statusCode,
                              String statusMessage, String contentType,
                              byte[] content) throws IOException {
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8), true);

        writer.println("HTTP/1.1 " + statusCode + " " + statusMessage);

        if (contentType.startsWith("text/")) {
            writer.println("Content-Type: " + contentType + "; charset=utf-8");
        } else {
            writer.println("Content-Type: " + contentType);
        }

        writer.println("Content-Length: " + content.length);
        writer.println("Connection: close");
        writer.println();

        out.write(content);
        out.flush();
    }

    private void sendError(OutputStream out, int statusCode,
                           String statusMessage) throws IOException {
        String errorHtml = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <title>" + statusCode + " " + statusMessage + "</title>\n" +
                "    <meta charset=\"utf-8\">\n" +
                "</head>\n" +
                "<body>\n" +
                "    <h1>" + statusCode + " " + statusMessage + "</h1>\n" +
                "    <p><a href=\"/\">Вернуться на главную</a></p>\n" +
                "</body>\n" +
                "</html>";

        byte[] errorBytes = errorHtml.getBytes(StandardCharsets.UTF_8);

        PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8), true);
        writer.println("HTTP/1.1 " + statusCode + " " + statusMessage);
        writer.println("Content-Type: text/html; charset=utf-8");
        writer.println("Content-Length: " + errorBytes.length);
        writer.println("Connection: close");
        writer.println();

        out.write(errorBytes);
        out.flush();
    }
}