package org.delcom.app.entities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SaleTest {

    @Test
    @DisplayName("Test Getters and Setters")
    void testGettersAndSetters() {
        // 1. Arrange (Siapkan Data)
        Sale sale = new Sale();
        UUID id = UUID.randomUUID();
        
        // Buat dummy product untuk mengetes relasi
        Product product = new Product();
        product.setName("Kopi Hitam");
        product.setPrice(15000.0);
        
        Integer quantity = 3;
        Double totalPrice = 45000.0;

        // 2. Act (Eksekusi Setter)
        sale.setId(id);
        sale.setProduct(product);
        sale.setQuantity(quantity);
        sale.setTotalPrice(totalPrice);

        // 3. Assert (Verifikasi Getter)
        assertEquals(id, sale.getId());
        assertEquals(quantity, sale.getQuantity());
        assertEquals(totalPrice, sale.getTotalPrice());
        
        // Verifikasi Relasi: Pastikan product yang diambil sama dengan yang diset
        assertNotNull(sale.getProduct());
        assertEquals("Kopi Hitam", sale.getProduct().getName());
        assertEquals(product, sale.getProduct());
    }

    @Test
    @DisplayName("Test PrePersist (onCreate) - Auto generate Sale Date")
    void testPrePersistLogic() {
        // Arrange
        Sale sale = new Sale();
        
        // Pastikan awal-awal tanggalnya masih null
        assertNull(sale.getSaleDate(), "Sale Date harusnya null sebelum onCreate dipanggil");

        // Act
        // Kita panggil manual method onCreate() karena ini Unit Test tanpa Database
        // Method ini protected, tapi bisa diakses karena package test sama dengan package entity
        sale.onCreate();

        // Assert
        assertNotNull(sale.getSaleDate(), "Sale Date tidak boleh null setelah onCreate");
        
        // Pastikan tanggalnya adalah waktu sekarang (toleransi 1 detik)
        assertTrue(sale.getSaleDate().isBefore(LocalDateTime.now().plusSeconds(1)));
        assertTrue(sale.getSaleDate().isAfter(LocalDateTime.now().minusSeconds(1)));
    }
}