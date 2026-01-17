package org.delcom.app.controllers;

import org.delcom.app.configs.ApiResponse;
import org.delcom.app.services.ShopService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChartAPIControllerTests {

    @Mock
    private ShopService shopService;

    @InjectMocks
    private ChartAPIController controller;

    // Ubah tipe data ini dari Map menjadi List<Object[]> sesuai error log
    private List<Object[]> mockChartData;

    @BeforeEach
    void setUp() {
        // Setup mock chart data sebagai List of Object Arrays
        mockChartData = new ArrayList<>();
        
        // Contoh data: ["Bulan", TotalPenjualan]
        mockChartData.add(new Object[]{"January", 1000000.0});
        mockChartData.add(new Object[]{"February", 1500000.0});
        mockChartData.add(new Object[]{"March", 1200000.0});
    }

    // ========== GET SALES DATA TESTS ==========

    @Test
    @DisplayName("getSalesData - Success")
    void testGetSalesData_Success() {
        // Mock Service Call
        // Sekarang tipe datanya cocok (List<Object[]>)
        when(shopService.getSalesChartData()).thenReturn(mockChartData);

        // Execute
        ResponseEntity<ApiResponse<Object>> response = controller.getSalesData();

        // Verify Status & Body Wrapper
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("success", response.getBody().getStatus());
        assertEquals("Data chart", response.getBody().getMessage());
        
        // Verify Data Content
        assertNotNull(response.getBody().getData());
        
        // Casting ke List karena kita tahu returnnya List
        List<?> responseList = (List<?>) response.getBody().getData();
        assertEquals(3, responseList.size()); // Harus ada 3 data sesuai setUp()
        assertEquals(mockChartData, response.getBody().getData());
        
        // Verify service was called
        verify(shopService, times(1)).getSalesChartData();
    }

    @Test
    @DisplayName("getSalesData - Empty Data")
    void testGetSalesData_EmptyData() {
        // Mock Service returning empty list
        List<Object[]> emptyData = Collections.emptyList();
        when(shopService.getSalesChartData()).thenReturn(emptyData);

        // Execute
        ResponseEntity<ApiResponse<Object>> response = controller.getSalesData();

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        // Pastikan datanya adalah List kosong
        Object data = response.getBody().getData();
        assertTrue(data instanceof List);
        assertTrue(((List<?>) data).isEmpty());
        
        verify(shopService, times(1)).getSalesChartData();
    }

    @Test
    @DisplayName("getSalesData - Null Data")
    void testGetSalesData_NullData() {
        // Mock Service returning null
        when(shopService.getSalesChartData()).thenReturn(null);

        // Execute
        ResponseEntity<ApiResponse<Object>> response = controller.getSalesData();

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        
        verify(shopService, times(1)).getSalesChartData();
    }

    @Test
    @DisplayName("getSalesData - Service Called Once")
    void testGetSalesData_ServiceCalledOnce() {
        // Mock Service Call
        when(shopService.getSalesChartData()).thenReturn(mockChartData);

        // Execute
        controller.getSalesData();

        // Verify service was called exactly once
        verify(shopService, times(1)).getSalesChartData();
        verifyNoMoreInteractions(shopService);
    }

    @Test
    @DisplayName("getSalesData - Response Structure Check")
    void testGetSalesData_ResponseStructure() {
        // Mock Service Call
        when(shopService.getSalesChartData()).thenReturn(mockChartData);

        // Execute
        ResponseEntity<ApiResponse<Object>> response = controller.getSalesData();

        // Verify response structure
        assertNotNull(response);
        assertNotNull(response.getBody());
        
        // Verify data type is List (not Map)
        Object data = response.getBody().getData();
        assertTrue(data instanceof List, "Data should be an instance of List");
        
        List<?> listData = (List<?>) data;
        assertFalse(listData.isEmpty());
        
        // Cek elemen pertama
        Object[] firstItem = (Object[]) listData.get(0);
        assertEquals("January", firstItem[0]);
    }
}