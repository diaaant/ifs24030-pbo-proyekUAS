package org.delcom.app.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ProductFormTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        // Menginisialisasi validator standar (Hibernate Validator)
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Test Valid ProductForm - Should have no violations")
    void testValidProductForm() {
        // Arrange
        ProductForm form = new ProductForm();
        form.setId("123");
        form.setName("Kopi Susu");
        form.setPrice(15000.0);
        form.setStock(10);
        form.setDescription("Enak sekali");
        
        // Mocking file upload (opsional, karena field image tidak ada validasi @NotNull)
        MultipartFile image = new MockMultipartFile("image", "test.jpg", "image/jpeg", "bytes".getBytes());
        form.setImage(image);

        // Act
        Set<ConstraintViolation<ProductForm>> violations = validator.validate(form);

        // Assert
        assertTrue(violations.isEmpty(), "Form seharusnya valid dan tidak ada error");
    }

    @Test
    @DisplayName("Test Invalid Name - Should fail validation")
    void testInvalidName() {
        ProductForm form = new ProductForm();
        form.setName(""); // Kosong (Blank)
        form.setPrice(1000.0);
        form.setStock(5);

        Set<ConstraintViolation<ProductForm>> violations = validator.validate(form);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("Nama produk wajib diisi")));
    }

    @Test
    @DisplayName("Test Invalid Price (Null & Negative) - Should fail validation")
    void testInvalidPrice() {
        // Case 1: Null Price
        ProductForm formNull = new ProductForm();
        formNull.setName("Test");
        formNull.setStock(5);
        formNull.setPrice(null);

        Set<ConstraintViolation<ProductForm>> violationsNull = validator.validate(formNull);
        assertTrue(violationsNull.stream().anyMatch(v -> v.getMessage().equals("Harga wajib diisi")));

        // Case 2: Negative Price
        ProductForm formNeg = new ProductForm();
        formNeg.setName("Test");
        formNeg.setStock(5);
        formNeg.setPrice(-5000.0);

        Set<ConstraintViolation<ProductForm>> violationsNeg = validator.validate(formNeg);
        assertTrue(violationsNeg.stream().anyMatch(v -> v.getMessage().equals("Harga tidak boleh negatif")));
    }

    @Test
    @DisplayName("Test Invalid Stock (Null & Negative) - Should fail validation")
    void testInvalidStock() {
        // Case 1: Null Stock
        ProductForm formNull = new ProductForm();
        formNull.setName("Test");
        formNull.setPrice(1000.0);
        formNull.setStock(null);

        Set<ConstraintViolation<ProductForm>> violationsNull = validator.validate(formNull);
        assertTrue(violationsNull.stream().anyMatch(v -> v.getMessage().equals("Stok wajib diisi")));

        // Case 2: Negative Stock
        ProductForm formNeg = new ProductForm();
        formNeg.setName("Test");
        formNeg.setPrice(1000.0);
        formNeg.setStock(-1);

        Set<ConstraintViolation<ProductForm>> violationsNeg = validator.validate(formNeg);
        assertTrue(violationsNeg.stream().anyMatch(v -> v.getMessage().equals("Stok tidak boleh negatif")));
    }

    @Test
    @DisplayName("Test Getters and Setters")
    void testGettersAndSetters() {
        ProductForm form = new ProductForm();
        MultipartFile mockFile = new MockMultipartFile("file", "test.txt", "text/plain", "content".getBytes());

        form.setId("ID-001");
        form.setName("Produk Test");
        form.setPrice(99.99);
        form.setStock(100);
        form.setDescription("Deskripsi Test");
        form.setImage(mockFile);

        assertEquals("ID-001", form.getId());
        assertEquals("Produk Test", form.getName());
        assertEquals(99.99, form.getPrice());
        assertEquals(100, form.getStock());
        assertEquals("Deskripsi Test", form.getDescription());
        assertEquals(mockFile, form.getImage());
    }
}