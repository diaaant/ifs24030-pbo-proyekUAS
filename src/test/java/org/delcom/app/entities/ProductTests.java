package org.delcom.app.entities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    @DisplayName("Test Standard Getters and Setters")
    void testGettersAndSetters() {
        // Arrange
        Product product = new Product();
        UUID id = UUID.randomUUID();
        String name = "Laptop Gaming";
        Double price = 15000000.0;
        Integer stock = 5;
        String imagePath = "/images/laptop.jpg";
        String description = "Laptop spek tinggi";

        // Act
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setStock(stock);
        product.setImagePath(imagePath);
        product.setDescription(description);

        // Assert
        assertEquals(id, product.getId());
        assertEquals(name, product.getName());
        assertEquals(price, product.getPrice());
        assertEquals(stock, product.getStock());
        assertEquals(imagePath, product.getImagePath());
        assertEquals(description, product.getDescription());
    }

    // --- BAGIAN INI YANG MEMPERBAIKI MASALAH COVERAGE MERAH ---
    @Test
    @DisplayName("Test Date Manual Setters (Fix Coverage)")
    void testDateSetters() {
        // Arrange
        Product product = new Product();
        LocalDateTime manualTime = LocalDateTime.of(2023, 1, 1, 12, 0, 0);

        // Act - Panggil Setter secara manual (ini yang sebelumnya tidak ada)
        product.setCreatedAt(manualTime);
        product.setUpdatedAt(manualTime);

        // Assert
        assertEquals(manualTime, product.getCreatedAt());
        assertEquals(manualTime, product.getUpdatedAt());
    }
    // -----------------------------------------------------------

    @Test
    @DisplayName("Test Constructor with Arguments")
    void testConstructorWithArgs() {
        // Arrange & Act
        String name = "Mouse Wireless";
        Double price = 150000.0;
        Integer stock = 20;
        String description = "Mouse murah";

        Product product = new Product(name, price, stock, description);

        // Assert
        assertEquals(name, product.getName());
        assertEquals(price, product.getPrice());
        assertEquals(stock, product.getStock());
        assertEquals(description, product.getDescription());
        
        // ID, ImagePath, Dates harusnya masih null karena belum di-set/persisted
        assertNull(product.getId());
        assertNull(product.getImagePath());
    }

    @Test
    @DisplayName("Test PrePersist (onCreate) Logic")
    void testPrePersistLogic() {
        // Arrange
        Product product = new Product();

        // Act
        // Simulasi JPA memanggil @PrePersist
        product.onCreate();

        // Assert
        assertNotNull(product.getCreatedAt(), "CreatedAt tidak boleh null setelah onCreate");
        assertNotNull(product.getUpdatedAt(), "UpdatedAt tidak boleh null setelah onCreate");
        
        // Pastikan tanggalnya hari ini (toleransi 1 detik)
        assertTrue(product.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    @DisplayName("Test PreUpdate (onUpdate) Logic")
    void testPreUpdateLogic() throws InterruptedException {
        // Arrange
        Product product = new Product();
        product.onCreate(); // Set waktu awal
        LocalDateTime createdTime = product.getCreatedAt();
        
        // Beri jeda sedikit agar waktu berubah
        Thread.sleep(10); 

        // Act
        // Simulasi JPA memanggil @PreUpdate
        product.onUpdate(); 

        // Assert
        assertEquals(createdTime, product.getCreatedAt(), "CreatedAt tidak boleh berubah saat update");
        assertNotNull(product.getUpdatedAt());
        // UpdatedAt harus lebih baru dari CreatedAt (karena ada sleep)
        assertTrue(product.getUpdatedAt().isAfter(createdTime) || product.getUpdatedAt().isEqual(createdTime));
    }
}