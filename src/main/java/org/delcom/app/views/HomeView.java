package org.delcom.app.views;

import org.delcom.app.entities.Product; // Pastikan Import ini ada
import org.delcom.app.entities.User;
import org.delcom.app.services.ShopService;
import org.delcom.app.utils.ConstUtil;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Controller
public class HomeView {

    private final ShopService shopService;

    public HomeView(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // 1. Cek User Login
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User) {
            User user = (User) auth.getPrincipal();
            model.addAttribute("auth", user);
        } else {
            return "redirect:/auth/logout";
        }

        // 2. Ambil semua produk (dengan pengecekan null safety)
        List<Product> allProducts = shopService.getAllProducts();
        if (allProducts == null) {
            allProducts = List.of(); // Kosongkan list jika null agar tidak error
        }

        // 3. Masukkan data statistik
        model.addAttribute("totalProducts", allProducts.size());
        
        // Cek sales null safety
        var allSales = shopService.getAllSales();
        model.addAttribute("totalSalesTransactions", (allSales != null) ? allSales.size() : 0);
        
        // Data Chart
        model.addAttribute("salesStats", shopService.getSalesChartData());
        
        // 4. Produk Terbaru (VERSI AMAN / SAFE MODE)
        // Kita filter dulu yang tanggalnya null, baru di sort
        List<Product> recentProducts = allProducts.stream()
                .filter(p -> p.getCreatedAt() != null) // HINDARI ERROR JIKA TANGGAL NULL
                .sorted(Comparator.comparing(Product::getCreatedAt).reversed())
                .limit(5)
                .toList();

        // Jika hasil filter kosong (misal semua tanggal null), ambil saja 5 data apa adanya
        if (recentProducts.isEmpty() && !allProducts.isEmpty()) {
            recentProducts = allProducts.stream().limit(5).toList();
        }

        model.addAttribute("recentProducts", recentProducts);

        return ConstUtil.TEMPLATE_PAGES_HOME;
    }
}