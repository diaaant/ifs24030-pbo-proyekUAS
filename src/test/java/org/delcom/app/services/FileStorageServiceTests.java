package org.delcom.app.services;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileStorageServiceTests {

    @InjectMocks
    private FileStorageService fileStorageService;

    private final String TEST_UPLOAD_DIR = "target/test-uploads-coverage";

    @BeforeEach
    void setUp() throws IOException {
        ReflectionTestUtils.setField(fileStorageService, "uploadDir", TEST_UPLOAD_DIR);
        Path path = Paths.get(TEST_UPLOAD_DIR);
        FileSystemUtils.deleteRecursively(path);
        Files.createDirectories(path);
    }

    @AfterEach
    void tearDown() throws IOException {
        FileSystemUtils.deleteRecursively(Paths.get(TEST_UPLOAD_DIR));
    }

    // ==========================================
    // STOREFILE() - COMPLETE BRANCH COVERAGE
    // Target Line 22: if (!Files.exists(uploadPath))
    // Target Line 29: if (originalFilename != null && originalFilename.contains("."))
    // ==========================================
    
    // ===== BRANCH LINE 29: TRUE PATH (HAS DOT) =====
    @Test
    @DisplayName("storeFile - [Line 29 TRUE] filename WITH dot")
    void testStoreFile_Line29_True_HasDot() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "image.jpg", 
            "image/jpeg", 
            "test content".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertTrue(result.startsWith("cover_"));
        assertTrue(result.endsWith(".jpg"));
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    // ===== BRANCH LINE 29: FALSE PATH (NO DOT) =====
    @Test
    @DisplayName("storeFile - [Line 29 FALSE] filename WITHOUT dot")
    void testStoreFile_Line29_False_NoDot() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "imagefile",  // NO DOT - makes condition FALSE
            "image/jpeg", 
            "test content".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertTrue(result.startsWith("cover_"));
        assertFalse(result.contains(".")); // No extension added
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    // ===== BRANCH LINE 29: FALSE PATH (NULL) =====
    @Test
    @DisplayName("storeFile - [Line 29 FALSE] filename is NULL")
    void testStoreFile_Line29_False_Null() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            null,  // NULL - makes condition FALSE via short-circuit
            "image/jpeg", 
            "test content".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertTrue(result.startsWith("cover_"));
        assertFalse(result.contains(".")); // No extension added
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    // ===== BRANCH LINE 22: TRUE PATH (Directory NOT exists) =====
    @Test
    @DisplayName("storeFile - [Line 22 TRUE] Directory NOT exists")
    void testStoreFile_Line22_True_DirNotExists() throws IOException {
        FileSystemUtils.deleteRecursively(Paths.get(TEST_UPLOAD_DIR));
        assertFalse(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "document.pdf", 
            "application/pdf", 
            "pdf content".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        // Verify directory was created (Line 23 executed)
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        assertTrue(result.startsWith("cover_"));
        assertTrue(result.endsWith(".pdf"));
    }
    
    // ===== BRANCH LINE 22: FALSE PATH (Directory exists) =====
    @Test
    @DisplayName("storeFile - [Line 22 FALSE] Directory already exists")
    void testStoreFile_Line22_False_DirExists() throws IOException {
        // Directory already exists from setUp()
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "image.jpg", 
            "image/jpeg", 
            "test content".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        // Line 23 NOT executed (directory creation skipped)
        assertTrue(result.startsWith("cover_"));
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    @Test
    @DisplayName("storeFile - Directory does NOT exist, filename with extension")
    void testStoreFile_DirNotExists_WithExtension() throws IOException {
        // Hapus directory untuk test path creation
        FileSystemUtils.deleteRecursively(Paths.get(TEST_UPLOAD_DIR));
        assertFalse(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "document.pdf", 
            "application/pdf", 
            "pdf content".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        // Verify directory was created
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        assertTrue(result.startsWith("cover_"));
        assertTrue(result.endsWith(".pdf"));
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    @Test
    @DisplayName("storeFile - Directory exists, filename WITHOUT extension")
    void testStoreFile_DirExists_NoExtension() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "noextension", 
            "text/plain", 
            "test".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertTrue(result.startsWith("cover_"));
        assertFalse(result.contains("."));
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    @Test
    @DisplayName("storeFile - Directory does NOT exist, filename WITHOUT extension")
    void testStoreFile_DirNotExists_NoExtension() throws IOException {
        FileSystemUtils.deleteRecursively(Paths.get(TEST_UPLOAD_DIR));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "plainfile", 
            "text/plain", 
            "content".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        assertTrue(result.startsWith("cover_"));
        assertFalse(result.contains("."));
    }
    
    @Test
    @DisplayName("storeFile - Directory exists, filename is NULL")
    void testStoreFile_DirExists_NullFilename() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            null, 
            "text/plain", 
            "test".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertTrue(result.startsWith("cover_"));
        assertFalse(result.contains("."));
    }
    
    @Test
    @DisplayName("storeFile - Directory does NOT exist, filename is NULL")
    void testStoreFile_DirNotExists_NullFilename() throws IOException {
        FileSystemUtils.deleteRecursively(Paths.get(TEST_UPLOAD_DIR));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            null, 
            "text/plain", 
            "test".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        assertFalse(result.contains("."));
    }
    
    @Test
    @DisplayName("storeFile - Empty string filename")
    void testStoreFile_EmptyFilename() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "", 
            "text/plain", 
            "test".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertFalse(result.contains("."));
    }
    
    @Test
    @DisplayName("storeFile - Multiple dots in filename")
    void testStoreFile_MultipleDots() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "archive.tar.gz", 
            "application/gzip", 
            "test".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertTrue(result.endsWith(".gz"));
    }
    
    @Test
    @DisplayName("storeFile - Dot at start (hidden file)")
    void testStoreFile_HiddenFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            ".gitignore", 
            "text/plain", 
            "test".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeFile(file, id);
        
        assertTrue(result.contains("."));
    }
    
    @Test
    @DisplayName("storeFile - Replace existing file")
    void testStoreFile_ReplaceExisting() throws IOException {
        UUID id = UUID.randomUUID();
        
        // Upload pertama
        MockMultipartFile file1 = new MockMultipartFile(
            "file", 
            "test.txt", 
            "text/plain", 
            "original content".getBytes()
        );
        String filename1 = fileStorageService.storeFile(file1, id);
        
        // Upload kedua dengan UUID sama (replace)
        MockMultipartFile file2 = new MockMultipartFile(
            "file", 
            "test.txt", 
            "text/plain", 
            "new content".getBytes()
        );
        String filename2 = fileStorageService.storeFile(file2, id);
        
        assertEquals(filename1, filename2);
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, filename2)));
    }

        
    // ==========================================
    // STORESTUDENTFILE() - COMPLETE BRANCH COVERAGE
    // Target Line 61: if (!Files.exists(uploadPath))
    // Target Line 68: if (originalFilename != null && originalFilename.contains("."))
    // ==========================================
    
    // ===== BRANCH LINE 68: TRUE PATH (HAS DOT) =====
    @Test
    @DisplayName("storeStudentFile - [Line 68 TRUE] filename WITH dot")
    void testStoreStudentFile_Line68_True_HasDot() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "card.jpg", 
            "image/jpeg", 
            "image data".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(result.startsWith("student_"));
        assertTrue(result.endsWith(".jpg"));
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    // ===== BRANCH LINE 68: FALSE PATH (NO DOT) =====
    @Test
    @DisplayName("storeStudentFile - [Line 68 FALSE] filename WITHOUT dot")
    void testStoreStudentFile_Line68_False_NoDot() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "cardfile",  // NO DOT - makes condition FALSE
            "image/jpeg", 
            "image data".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(result.startsWith("student_"));
        assertFalse(result.contains(".")); // No extension
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    // ===== BRANCH LINE 68: FALSE PATH (NULL) =====
    @Test
    @DisplayName("storeStudentFile - [Line 68 FALSE] filename is NULL")
    void testStoreStudentFile_Line68_False_Null() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            null,  // NULL - makes condition FALSE
            "image/jpeg", 
            "image data".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(result.startsWith("student_"));
        assertFalse(result.contains(".")); // No extension
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    // ===== BRANCH LINE 61: TRUE PATH (Directory NOT exists) =====
    @Test
    @DisplayName("storeStudentFile - [Line 61 TRUE] Directory NOT exists")
    void testStoreStudentFile_Line61_True_DirNotExists() throws IOException {
        FileSystemUtils.deleteRecursively(Paths.get(TEST_UPLOAD_DIR));
        assertFalse(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "photo.png", 
            "image/png", 
            "photo data".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        // Verify directory was created
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        assertTrue(result.startsWith("student_"));
        assertTrue(result.endsWith(".png"));
    }
    
    // ===== BRANCH LINE 61: FALSE PATH (Directory exists) =====
    @Test
    @DisplayName("storeStudentFile - [Line 61 FALSE] Directory already exists")
    void testStoreStudentFile_Line61_False_DirExists() throws IOException {
        // Directory already exists from setUp()
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "card.pdf", 
            "application/pdf", 
            "data".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(result.startsWith("student_"));
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR, result)));
    }
    
    @Test
    @DisplayName("storeStudentFile - Directory does NOT exist, filename with extension")
    void testStoreStudentFile_DirNotExists_WithExtension() throws IOException {
        FileSystemUtils.deleteRecursively(Paths.get(TEST_UPLOAD_DIR));
        assertFalse(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "photo.png", 
            "image/png", 
            "photo data".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        assertTrue(result.startsWith("student_"));
        assertTrue(result.endsWith(".png"));
    }
    
    @Test
    @DisplayName("storeStudentFile - Directory exists, filename WITHOUT extension")
    void testStoreStudentFile_DirExists_NoExtension() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "document", 
            "text/plain", 
            "data".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(result.startsWith("student_"));
        assertFalse(result.contains("."));
    }
    
    @Test
    @DisplayName("storeStudentFile - Directory does NOT exist, filename WITHOUT extension")
    void testStoreStudentFile_DirNotExists_NoExtension() throws IOException {
        FileSystemUtils.deleteRecursively(Paths.get(TEST_UPLOAD_DIR));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "file", 
            "application/octet-stream", 
            "binary".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        assertFalse(result.contains("."));
    }
    
    @Test
    @DisplayName("storeStudentFile - Directory exists, filename is NULL")
    void testStoreStudentFile_DirExists_NullFilename() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            null, 
            "text/plain", 
            "test".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(result.startsWith("student_"));
        assertFalse(result.contains("."));
    }
    
    @Test
    @DisplayName("storeStudentFile - Directory does NOT exist, filename is NULL")
    void testStoreStudentFile_DirNotExists_NullFilename() throws IOException {
        FileSystemUtils.deleteRecursively(Paths.get(TEST_UPLOAD_DIR));
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            null, 
            "text/plain", 
            "test".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(Files.exists(Paths.get(TEST_UPLOAD_DIR)));
        assertFalse(result.contains("."));
    }
    
    @Test
    @DisplayName("storeStudentFile - Empty filename")
    void testStoreStudentFile_EmptyFilename() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "", 
            "text/plain", 
            "test".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertFalse(result.contains("."));
    }
    
    @Test
    @DisplayName("storeStudentFile - Multiple dots")
    void testStoreStudentFile_MultipleDots() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "backup.tar.gz", 
            "application/gzip", 
            "data".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(result.endsWith(".gz"));
    }
    
    @Test
    @DisplayName("storeStudentFile - Hidden file")
    void testStoreStudentFile_HiddenFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            ".htaccess", 
            "text/plain", 
            "config".getBytes()
        );
        UUID id = UUID.randomUUID();
        
        String result = fileStorageService.storeStudentFile(file, id);
        
        assertTrue(result.contains("."));
    }
    
    @Test
    @DisplayName("storeStudentFile - Replace existing file")
    void testStoreStudentFile_ReplaceExisting() throws IOException {
        UUID id = UUID.randomUUID();
        
        MockMultipartFile file1 = new MockMultipartFile(
            "file", 
            "id.pdf", 
            "application/pdf", 
            "old data".getBytes()
        );
        String filename1 = fileStorageService.storeStudentFile(file1, id);
        
        MockMultipartFile file2 = new MockMultipartFile(
            "file", 
            "id.pdf", 
            "application/pdf", 
            "new data".getBytes()
        );
        String filename2 = fileStorageService.storeStudentFile(file2, id);
        
        assertEquals(filename1, filename2);
    }

    // ==========================================
    // EXTRACT FILE EXTENSION TESTS (Helper Method)
    // ==========================================
    
    @Test
    @DisplayName("extractFileExtension - filename is NULL")
    void testExtractFileExtension_Null() throws Exception {
        // Use reflection to test private method
        java.lang.reflect.Method method = FileStorageService.class
            .getDeclaredMethod("extractFileExtension", String.class);
        method.setAccessible(true);
        
        String result = (String) method.invoke(fileStorageService, (String) null);
        
        assertEquals("", result);
    }
    
    @Test
    @DisplayName("extractFileExtension - filename WITHOUT dot")
    void testExtractFileExtension_NoDot() throws Exception {
        java.lang.reflect.Method method = FileStorageService.class
            .getDeclaredMethod("extractFileExtension", String.class);
        method.setAccessible(true);
        
        String result = (String) method.invoke(fileStorageService, "filename");
        
        assertEquals("", result);
    }
    
    @Test
    @DisplayName("extractFileExtension - filename WITH dot")
    void testExtractFileExtension_WithDot() throws Exception {
        java.lang.reflect.Method method = FileStorageService.class
            .getDeclaredMethod("extractFileExtension", String.class);
        method.setAccessible(true);
        
        String result = (String) method.invoke(fileStorageService, "file.jpg");
        
        assertEquals(".jpg", result);
    }
    
    @Test
    @DisplayName("extractFileExtension - multiple dots")
    void testExtractFileExtension_MultipleDots() throws Exception {
        java.lang.reflect.Method method = FileStorageService.class
            .getDeclaredMethod("extractFileExtension", String.class);
        method.setAccessible(true);
        
        String result = (String) method.invoke(fileStorageService, "archive.tar.gz");
        
        assertEquals(".gz", result);
    }
    
    @Test
    @DisplayName("extractFileExtension - empty string")
    void testExtractFileExtension_EmptyString() throws Exception {
        java.lang.reflect.Method method = FileStorageService.class
            .getDeclaredMethod("extractFileExtension", String.class);
        method.setAccessible(true);
        
        String result = (String) method.invoke(fileStorageService, "");
        
        assertEquals("", result);
    }

    // ==========================================
    // DELETE, LOAD, EXISTS TESTS
    // ==========================================
    
    @Test
    @DisplayName("deleteFile - Success")
    void testDeleteFile_Success() throws IOException {
        String filename = "delete_me.txt";
        Path filePath = Paths.get(TEST_UPLOAD_DIR, filename);
        Files.write(filePath, "content".getBytes());
        
        assertTrue(Files.exists(filePath));
        
        boolean result = fileStorageService.deleteFile(filename);
        
        assertTrue(result);
        assertFalse(Files.exists(filePath));
    }
    
    @Test
    @DisplayName("deleteFile - File not found")
    void testDeleteFile_NotFound() {
        boolean result = fileStorageService.deleteFile("nonexistent.txt");
        
        assertFalse(result);
    }
    
    @Test
    @DisplayName("deleteFile - IOException (directory)")
    void testDeleteFile_IOException() throws IOException {
        Path dir = Paths.get(TEST_UPLOAD_DIR, "locked_dir");
        Files.createDirectories(dir);
        Files.write(dir.resolve("file.txt"), "data".getBytes());
        
        boolean result = fileStorageService.deleteFile("locked_dir");
        
        assertFalse(result);
    }
    
    @Test
    @DisplayName("loadFile - Returns correct path")
    void testLoadFile() {
        String filename = "test.txt";
        Path expected = Paths.get(TEST_UPLOAD_DIR, filename);
        
        Path result = fileStorageService.loadFile(filename);
        
        assertEquals(expected, result);
    }
    
    @Test
    @DisplayName("fileExists - File exists")
    void testFileExists_True() throws IOException {
        String filename = "exists.txt";
        Files.write(Paths.get(TEST_UPLOAD_DIR, filename), "data".getBytes());
        
        assertTrue(fileStorageService.fileExists(filename));
    }
    
    @Test
    @DisplayName("fileExists - File does not exist")
    void testFileExists_False() {
        assertFalse(fileStorageService.fileExists("not_found.txt"));
    }
}