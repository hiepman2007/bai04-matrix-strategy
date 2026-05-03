package main.java.com.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Utility class for cross-platform file path handling.
 * Uses File.separator and java.nio.file.Path to ensure
 * compatibility across Windows, Linux, and macOS.
 */
public class FilePathUtil {

    private static final Logger logger = LoggerFactory.getLogger(FilePathUtil.class);

    /**
     * ❌ HARDCODED (Windows-style) — sẽ fail trên Linux/macOS
     * Chỉ dùng để demo lỗi cross-platform
     */
    public static String buildPathHardcoded(String dir, String filename) {
        // Dùng dấu \ cứng → chạy được trên Windows, lỗi trên Linux/macOS
        String path = dir + "\\" + filename;
        logger.warn("Hardcoded path (Windows-only): {}", path);
        return path;
    }

    /**
     * ✅ PORTABLE — dùng File.separator
     * Tự động dùng '/' trên Linux/macOS, '\' trên Windows
     */
    public static String buildPathWithSeparator(String dir, String filename) {
        String path = dir + File.separator + filename;
        logger.info("Portable path (File.separator): {}", path);
        return path;
    }

    /**
     * ✅ PORTABLE — dùng java.nio.file.Path (cách hiện đại nhất)
     * Path.of() xử lý separator tự động theo OS
     */
    public static String buildPathWithNio(String dir, String filename) {
        Path path = Paths.get(dir, filename);
        logger.info("Portable path (NIO Path): {}", path.toString());
        return path.toString();
    }

    /**
     * ✅ Lấy separator của OS hiện tại
     */
    public static String getOsSeparator() {
        return File.separator;
    }

    /**
     * ✅ Normalize path — chuyển mọi separator về chuẩn của OS hiện tại
     */
    public static String normalizePath(String rawPath) {
        // Thay cả '/' và '\' bằng separator của OS hiện tại
        String normalized = rawPath
                .replace("/", File.separator)
                .replace("\\", File.separator);
        logger.info("Normalized path: {} -> {}", rawPath, normalized);
        return normalized;
    }
}
