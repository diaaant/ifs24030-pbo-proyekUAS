package org.delcom.app.repositories;

import org.delcom.app.entities.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface SaleRepository extends JpaRepository<Sale, UUID> {
    // Query untuk Chart: Total penjualan per produk
    @Query("SELECT s.product.name, SUM(s.quantity) FROM Sale s GROUP BY s.product.name")
    List<Object[]> countTotalSalesByProduct();
}