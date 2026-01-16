package org.delcom.app.views;

import org.delcom.app.dto.ProductForm;
import org.delcom.app.entities.Product;
import org.delcom.app.services.ShopService;
import org.delcom.app.utils.ConstUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.UUID;

@Controller
@RequestMapping("/shop")
public class ShopView {

    private final ShopService shopService;

    public ShopView(ShopService shopService) {
        this.shopService = shopService;
    }

    // 1. Dashboard & Chart
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Data untuk chart dikirim sebagai atribut model (atau bisa via API call)
        model.addAttribute("salesData", shopService.getSalesChartData());
        return ConstUtil.TEMPLATE_SHOP_DASHBOARD;
    }

    // 2. Daftar Produk
    @GetMapping("/products")
    public String listProducts(Model model) {
        model.addAttribute("products", shopService.getAllProducts());
        return ConstUtil.TEMPLATE_SHOP_PRODUCTS;
    }

    // 3. Form Tambah
    @GetMapping("/products/add")
    public String showAddForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        return ConstUtil.TEMPLATE_SHOP_FORM;
    }

    // 4. Form Edit
    @GetMapping("/products/edit/{id}")
    public String showEditForm(@PathVariable UUID id, Model model) {
        Product p = shopService.getProductById(id);
        ProductForm form = new ProductForm();
        form.setId(p.getId().toString());
        form.setName(p.getName());
        form.setPrice(p.getPrice());
        form.setStock(p.getStock());
        form.setDescription(p.getDescription());
        
        model.addAttribute("productForm", form);
        return ConstUtil.TEMPLATE_SHOP_FORM;
    }

    // 5. Simpan Data (Tambah/Ubah)
    @PostMapping("/products/save")
    public String saveProduct(@Valid @ModelAttribute("productForm") ProductForm form,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return ConstUtil.TEMPLATE_SHOP_FORM;
        }
        try {
            shopService.saveProduct(form);
            redirectAttributes.addFlashAttribute("success", "Produk berhasil disimpan!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Gagal mengupload gambar.");
        }
        return "redirect:/shop/products";
    }

    // 6. Detail Produk
    @GetMapping("/products/detail/{id}")
    public String detailProduct(@PathVariable UUID id, Model model) {
        model.addAttribute("product", shopService.getProductById(id));
        return ConstUtil.TEMPLATE_SHOP_DETAIL;
    }

    // 7. Hapus Data
    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        shopService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("success", "Produk berhasil dihapus.");
        return "redirect:/shop/products";
    }

    // 8. Proses Penjualan (Sederhana)
    @PostMapping("/sales/create")
    public String createSale(@RequestParam("productId") UUID productId,
                             @RequestParam("quantity") Integer quantity,
                             RedirectAttributes redirectAttributes) {
        try {
            shopService.processSale(productId, quantity);
            redirectAttributes.addFlashAttribute("success", "Penjualan berhasil dicatat!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/shop/products";
    }

    // Masukkan ke dalam class ShopView

    // 9. Tampilan Riwayat Penjualan
    @GetMapping("/sales")
    public String listSales(Model model) {
        // Mengambil semua data penjualan dari service
        model.addAttribute("sales", shopService.getAllSales());
        return ConstUtil.TEMPLATE_SHOP_SALES;
}
}