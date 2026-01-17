package org.delcom.app.services;

import org.delcom.app.dto.ProductForm;
import org.delcom.app.entities.Product;
import org.delcom.app.entities.Sale;
import org.delcom.app.repositories.ProductRepository;
import org.delcom.app.repositories.SaleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShopServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private ShopService shopService;

    // --- TEST READ OPERATIONS ---

    @Test
    @DisplayName("getAllProducts - Should return list of products")
    void testGetAllProducts() {
        List<Product> products = Arrays.asList(new Product(), new Product());
        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = shopService.getAllProducts();

        assertEquals(2, result.size());
        verify(productRepository).findAll();
    }

    @Test
    @DisplayName("getProductById - Should return product when exists")
    void testGetProductById() {
        UUID id = UUID.randomUUID();
        Product product = new Product();
        product.setId(id);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        Product result = shopService.getProductById(id);

        assertNotNull(result);
        assertEquals(id, result.getId());
    }

    @Test
    @DisplayName("getProductById - Should return null when not exists")
    void testGetProductById_NotFound() {
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        Product result = shopService.getProductById(id);

        assertNull(result);
        verify(productRepository).findById(id);
    }

    @Test
    @DisplayName("getAllSales - Should return list of sales")
    void testGetAllSales() {
        List<Sale> sales = Arrays.asList(new Sale(), new Sale());
        when(saleRepository.findAll()).thenReturn(sales);

        List<Sale> result = shopService.getAllSales();

        assertEquals(2, result.size());
        verify(saleRepository).findAll();
    }

    // --- TEST SAVE PRODUCT (CREATE & UPDATE) ---

    @Test
    @DisplayName("saveProduct (Create New) - Should save product and store file")
    void testSaveProduct_New() throws IOException {
        ProductForm form = new ProductForm();
        form.setName("Barang Baru");
        form.setPrice(1000.0);
        form.setStock(10);
        form.setDescription("Desc");
        
        MockMultipartFile file = new MockMultipartFile("image", "test.jpg", "image/jpeg", "content".getBytes());
        form.setImage(file);

        Product savedProduct = new Product("Barang Baru", 1000.0, 10, "Desc");
        savedProduct.setId(UUID.randomUUID()); 
        
        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);
        when(fileStorageService.storeFile(any(), any())).thenReturn("generated-filename.jpg");

        shopService.saveProduct(form);

        verify(fileStorageService).storeFile(eq(file), any(UUID.class));
        verify(productRepository, atLeast(2)).save(any(Product.class));
    }

    @Test
    @DisplayName("saveProduct (Create New Without Image) - Should save product without file")
    void testSaveProduct_NewWithoutImage() throws IOException {
        ProductForm form = new ProductForm();
        form.setName("Barang Tanpa Gambar");
        form.setPrice(1500.0);
        form.setStock(5);
        form.setDescription("No Image");
        // Tidak set image atau set null

        Product savedProduct = new Product("Barang Tanpa Gambar", 1500.0, 5, "No Image");
        savedProduct.setId(UUID.randomUUID());
        
        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        shopService.saveProduct(form);

        verify(fileStorageService, never()).storeFile(any(), any());
        verify(fileStorageService, never()).deleteFile(any());
        verify(productRepository, atLeast(2)).save(any(Product.class));
    }

    @Test
    @DisplayName("saveProduct (Create with Empty ID String) - Should treat as new product")
    void testSaveProduct_EmptyIdString() throws IOException {
        ProductForm form = new ProductForm();
        form.setId(""); // Empty string
        form.setName("Barang Baru");
        form.setPrice(2000.0);
        form.setStock(7);
        form.setDescription("Empty ID");

        Product savedProduct = new Product("Barang Baru", 2000.0, 7, "Empty ID");
        savedProduct.setId(UUID.randomUUID());
        
        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        shopService.saveProduct(form);

        verify(productRepository, never()).findById(any());
        verify(productRepository, atLeast(2)).save(any(Product.class));
    }

    @Test
    @DisplayName("saveProduct (With Empty Image File) - Should not store file")
    void testSaveProduct_EmptyImageFile() throws IOException {
        ProductForm form = new ProductForm();
        form.setName("Product Empty Image");
        form.setPrice(3000.0);
        form.setStock(12);
        form.setDescription("Empty image test");
        
        // Mock empty file
        MockMultipartFile emptyFile = new MockMultipartFile("image", "", "image/jpeg", new byte[0]);
        form.setImage(emptyFile);

        Product savedProduct = new Product("Product Empty Image", 3000.0, 12, "Empty image test");
        savedProduct.setId(UUID.randomUUID());
        
        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        shopService.saveProduct(form);

        verify(fileStorageService, never()).storeFile(any(), any());
        verify(fileStorageService, never()).deleteFile(any());
        verify(productRepository, atLeast(2)).save(any(Product.class));
    }

    @Test
    @DisplayName("saveProduct (Update with Empty Image File) - Should not change image")
    void testSaveProduct_UpdateWithEmptyImageFile() throws IOException {
        UUID id = UUID.randomUUID();
        String oldImage = "existing-image.jpg";
        
        Product existingProduct = new Product();
        existingProduct.setId(id);
        existingProduct.setImagePath(oldImage);
        existingProduct.setName("Old Product");
        
        ProductForm form = new ProductForm();
        form.setId(id.toString());
        form.setName("Updated Product");
        form.setPrice(4000.0);
        form.setStock(15);
        form.setDescription("Update with empty image");
        
        // Mock empty file
        MockMultipartFile emptyFile = new MockMultipartFile("image", "", "image/jpeg", new byte[0]);
        form.setImage(emptyFile);

        when(productRepository.findById(id)).thenReturn(Optional.of(existingProduct));

        shopService.saveProduct(form);

        verify(fileStorageService, never()).deleteFile(any());
        verify(fileStorageService, never()).storeFile(any(), any());
        assertEquals("Updated Product", existingProduct.getName());
        assertEquals(oldImage, existingProduct.getImagePath()); // Image tidak berubah
    }

    @Test
    @DisplayName("saveProduct (Update Existing) - Should update fields and delete old file")
    void testSaveProduct_Update() throws IOException {
        UUID id = UUID.randomUUID();
        String oldImage = "old-image.jpg";
        
        Product existingProduct = new Product();
        existingProduct.setId(id);
        existingProduct.setImagePath(oldImage);
        
        ProductForm form = new ProductForm();
        form.setId(id.toString());
        form.setName("Update Nama");
        form.setPrice(2000.0);
        form.setStock(5);
        form.setDescription("New Desc");
        
        MockMultipartFile newFile = new MockMultipartFile("image", "new.jpg", "image/jpeg", "content".getBytes());
        form.setImage(newFile);

        when(productRepository.findById(id)).thenReturn(Optional.of(existingProduct));
        when(fileStorageService.storeFile(any(), any())).thenReturn("new-image.jpg");

        shopService.saveProduct(form);

        verify(fileStorageService).deleteFile(oldImage);
        verify(fileStorageService).storeFile(eq(newFile), eq(id));
        assertEquals("Update Nama", existingProduct.getName());
        assertEquals(2000.0, existingProduct.getPrice());
        assertEquals(5, existingProduct.getStock());
    }

    @Test
    @DisplayName("saveProduct (Update Without Changing Image) - Should not delete or store file")
    void testSaveProduct_UpdateWithoutImage() throws IOException {
        UUID id = UUID.randomUUID();
        String oldImage = "old-image.jpg";
        
        Product existingProduct = new Product();
        existingProduct.setId(id);
        existingProduct.setImagePath(oldImage);
        existingProduct.setName("Old Name");
        
        ProductForm form = new ProductForm();
        form.setId(id.toString());
        form.setName("Updated Name");
        form.setPrice(3000.0);
        form.setStock(8);
        form.setDescription("Updated Desc");
        // Tidak set image (null atau empty)

        when(productRepository.findById(id)).thenReturn(Optional.of(existingProduct));

        shopService.saveProduct(form);

        verify(fileStorageService, never()).deleteFile(any());
        verify(fileStorageService, never()).storeFile(any(), any());
        assertEquals("Updated Name", existingProduct.getName());
        assertEquals(oldImage, existingProduct.getImagePath()); // Image tetap sama
    }

    // --- TEST DELETE PRODUCT ---

    @Test
    @DisplayName("deleteProduct - Should delete file and entity")
    void testDeleteProduct() {
        UUID id = UUID.randomUUID();
        Product product = new Product();
        product.setId(id);
        product.setImagePath("img.jpg");

        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        shopService.deleteProduct(id);

        verify(fileStorageService).deleteFile("img.jpg");
        verify(productRepository).delete(product);
    }

    @Test
    @DisplayName("deleteProduct - Should do nothing when product not found")
    void testDeleteProduct_NotFound() {
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        shopService.deleteProduct(id);

        verify(fileStorageService, never()).deleteFile(any());
        verify(productRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deleteProduct - Should delete product without image")
    void testDeleteProduct_NoImage() {
        UUID id = UUID.randomUUID();
        Product product = new Product();
        product.setId(id);
        product.setImagePath(null); // Tidak ada image

        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        shopService.deleteProduct(id);

        verify(fileStorageService, never()).deleteFile(any());
        verify(productRepository).delete(product);
    }

    // --- TEST PROCESS SALE (TRANSACTION) ---

    @Test
    @DisplayName("processSale - Success - Should reduce stock and save sale")
    void testProcessSale_Success() {
        UUID productId = UUID.randomUUID();
        Product product = new Product();
        product.setId(productId);
        product.setPrice(5000.0);
        product.setStock(10);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        shopService.processSale(productId, 3);

        assertEquals(7, product.getStock());
        verify(productRepository).save(product);
        verify(saleRepository).save(any(Sale.class));
    }

    @Test
    @DisplayName("processSale - Failed (Insufficient Stock) - Should throw Exception")
    void testProcessSale_InsufficientStock() {
        UUID productId = UUID.randomUUID();
        Product product = new Product();
        product.setId(productId);
        product.setStock(2);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Exception exception = assertThrows(RuntimeException.class, () -> {
            shopService.processSale(productId, 5);
        });

        assertEquals("Stok tidak mencukupi!", exception.getMessage());
        verify(saleRepository, never()).save(any());
    }

    @Test
    @DisplayName("processSale - Failed (Product Not Found) - Should throw Exception")
    void testProcessSale_ProductNotFound() {
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            shopService.processSale(productId, 3);
        });

        assertEquals("Stok tidak mencukupi!", exception.getMessage());
        verify(saleRepository, never()).save(any());
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("getSalesChartData - Should return repository result")
    void testGetSalesChartData() {
        List<Object[]> mockData = new ArrayList<>();
        mockData.add(new Object[]{"Jan", 100});
        
        when(saleRepository.countTotalSalesByProduct()).thenReturn(mockData);

        List<Object[]> result = shopService.getSalesChartData();

        assertEquals(mockData, result);
        verify(saleRepository).countTotalSalesByProduct();
    }
}