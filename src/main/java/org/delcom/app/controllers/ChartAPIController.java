package org.delcom.app.controllers;

import org.delcom.app.configs.ApiResponse;
import org.delcom.app.services.ShopService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chart")
public class ChartAPIController {
    private final ShopService shopService;

    public ChartAPIController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/sales")
    public ResponseEntity<ApiResponse<Object>> getSalesData() {
        return ResponseEntity.ok(new ApiResponse<>("success", "Data chart", shopService.getSalesChartData()));
    }
}