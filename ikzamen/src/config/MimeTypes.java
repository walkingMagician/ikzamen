package config;

import java.util.HashMap;
import java.util.Map;

public class MimeTypes {
    private static final Map<String, String> mimeTypes = new HashMap<>();

    static {
        mimeTypes.put("txt", "text/plain");
        mimeTypes.put("png", "image/png");
        mimeTypes.put("jpg", "image/jpeg");
        mimeTypes.put("jpeg", "image/jpeg");
        mimeTypes.put("html", "text/html");
        mimeTypes.put("htm", "text/html");
        mimeTypes.put("css", "text/css");
    }

    public static String getMimeType(String extension) {
        return mimeTypes.getOrDefault(extension.toLowerCase(), "application/octet-stream");
    }

    public static String getExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < filename.length() - 1) {
            return filename.substring(dotIndex + 1);
        }
        return "";
    }

    public static boolean isTextExtension(String extension) {
        String ext = extension.toLowerCase();
        return ext.equals("txt") || ext.equals("html") || ext.equals("htm") || ext.equals("css");
    }
}