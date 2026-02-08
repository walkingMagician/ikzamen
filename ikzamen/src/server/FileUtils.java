package server;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtils {

    public static boolean fileExists(String filePath) {
        File file = new File(filePath);
        return file.exists() && file.isFile();
    }

    public static byte[] readFileBytes(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        return Files.readAllBytes(path);
    }

    public static byte[] readTextFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        return content.getBytes(StandardCharsets.UTF_8);
    }

    public static String getContentType(String filename) {
        String extension = config.MimeTypes.getExtension(filename);
        return config.MimeTypes.getMimeType(extension);
    }

    public static boolean isTextFile(String filename) {
        String extension = config.MimeTypes.getExtension(filename);
        return config.MimeTypes.isTextExtension(extension);
    }
}