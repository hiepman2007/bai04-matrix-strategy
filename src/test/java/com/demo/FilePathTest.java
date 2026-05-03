package test.java.com.demo;

import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FilePathTest — kiểm thử đa hệ điều hành với Matrix Strategy.
 *
 * Bài 4 yêu cầu:
 *  1. Test hardcoded path '\'  → cố tình FAIL trên Linux/macOS
 *  2. Refactor dùng File.separator / NIO Path → PASS trên mọi OS
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FilePathTest {

    private static final Logger logger = LoggerFactory.getLogger(FilePathTest.class);
    private static final String OS_NAME = System.getProperty("os.name");

    @BeforeAll
    static void printEnvironment() {
        logger.info("=== Running on OS: {} ===", OS_NAME);
        logger.info("File.separator = '{}'", File.separator);
        System.out.println("OS: " + OS_NAME);
        System.out.println("File.separator: '" + File.separator + "'");
    }

    // ════════════════════════════════════════════════════════
    // PHẦN 1: HARDCODED PATH — Cố tình gây lỗi cross-platform
    // ════════════════════════════════════════════════════════

    /**
     * ❌ Test này PASS trên Windows, FAIL trên Linux/macOS.
     * Mục đích: chứng minh vấn đề "It works on my machine".
     *
     * Trên Linux/macOS: File.separator = '/'
     * → path đúng là "logs/app.log"
     * → hardcoded "logs\\app.log" KHÔNG khớp → AssertionError
     */
    @Test
    @Order(1)
    @DisplayName("❌ [INTENTIONAL FAIL on Linux/macOS] Hardcoded Windows backslash path")
    void testHardcodedWindowsPath_IntentionallyFailsOnLinuxMac() {
        logger.warn("This test is EXPECTED to fail on Linux/macOS (Matrix demo)");

        String dir      = "logs";
        String filename = "app.log";

        // ❌ Dùng dấu '\' cứng — chỉ đúng trên Windows
        String hardcodedPath = dir + "\\" + filename;

        // Tạo expected path theo OS thực tế
        String expectedPath = dir + File.separator + filename;

        logger.info("Hardcoded path : '{}'", hardcodedPath);
        logger.info("Expected path  : '{}'", expectedPath);

        // Trên Windows: cả hai đều là "logs\app.log" → PASS
        // Trên Linux/macOS: hardcoded="logs\app.log", expected="logs/app.log" → FAIL ❌
        assertEquals(expectedPath, hardcodedPath,
            "CROSS-PLATFORM BUG: Hardcoded '\\' fails on Linux/macOS! " +
            "OS=" + OS_NAME + " | separator='" + File.separator + "'"
        );
    }

    // ════════════════════════════════════════════════════════
    // PHẦN 2: PORTABLE PATH — Refactored, pass trên mọi OS
    // ════════════════════════════════════════════════════════

    @Test
    @Order(2)
    @DisplayName("✅ [ALL OS] File.separator — portable path building")
    void testPortablePathWithFileSeparator() {
        String result = FilePathUtil.buildPathWithSeparator("logs", "app.log");

        // Kiểm tra path chứa đúng separator của OS hiện tại
        assertTrue(result.contains(File.separator),
            "Path must use OS separator '" + File.separator + "', got: " + result);

        // Kiểm tra format tổng thể
        assertEquals("logs" + File.separator + "app.log", result);
        logger.info("✅ File.separator test passed on {}: '{}'", OS_NAME, result);
    }

    @Test
    @Order(3)
    @DisplayName("✅ [ALL OS] java.nio.file.Path — modern portable path")
    void testPortablePathWithNio() {
        String result = FilePathUtil.buildPathWithNio("logs", "app.log");
        Path   expected = Paths.get("logs", "app.log");

        assertEquals(expected.toString(), result,
            "NIO Path should be portable across all OS");

        assertFalse(result.isEmpty());
        logger.info("✅ NIO Path test passed on {}: '{}'", OS_NAME, result);
    }

    @Test
    @Order(4)
    @DisplayName("✅ [ALL OS] Multi-level path with NIO")
    void testMultiLevelNioPath() {
        Path path = Paths.get("home", "user", "documents", "report.txt");

        // Không chứa hardcoded separator
        assertNotNull(path);
        assertTrue(path.toString().contains("report.txt"));
        assertEquals(4, path.getNameCount(), "Path should have 4 segments");

        logger.info("✅ Multi-level path on {}: '{}'", OS_NAME, path);
    }

    @Test
    @Order(5)
    @DisplayName("✅ [ALL OS] normalizePath converts any separator to OS default")
    void testNormalizePath() {
        // Input có thể là Windows style hoặc Unix style
        String windowsStyle = "logs\\2024\\app.log";
        String unixStyle    = "logs/2024/app.log";

        String normalizedFromWindows = FilePathUtil.normalizePath(windowsStyle);
        String normalizedFromUnix    = FilePathUtil.normalizePath(unixStyle);

        // Sau normalize, cả hai phải giống nhau và dùng đúng separator của OS
        assertEquals(normalizedFromWindows, normalizedFromUnix,
            "Both paths should normalize to the same result");

        assertTrue(normalizedFromWindows.contains("app.log"));
        logger.info("✅ Normalize test passed on {}: '{}'", OS_NAME, normalizedFromWindows);
    }

    @Test
    @Order(6)
    @DisplayName("✅ [ALL OS] Verify OS separator is either / or \\")
    void testOsSeparatorIsValid() {
        String sep = FilePathUtil.getOsSeparator();

        assertTrue(
            sep.equals("/") || sep.equals("\\"),
            "Separator must be '/' or '\\', got: '" + sep + "'"
        );

        logger.info("✅ OS='{}', separator='{}'", OS_NAME, sep);

        // In ra để dễ đọc trong GitHub Actions log
        if (sep.equals("/")) {
            System.out.println("Running on Unix-based OS (Linux/macOS) — separator: '/'");
        } else {
            System.out.println("Running on Windows — separator: '\\'");
        }
    }
}
