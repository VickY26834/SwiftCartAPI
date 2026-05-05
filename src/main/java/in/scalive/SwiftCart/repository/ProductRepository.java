package in.scalive.SwiftCart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.scalive.SwiftCart.entity.Product;


public interface ProductRepository extends JpaRepository<Product, Long>{
        Optional<Product>  findBySku(String sku);
        boolean existsBySku(String sku);
        List<Product> findByIsAvailableTrue();
        List<Product> findByCategoryIgnoreCase(String category);
        List<Product> findByPriceBetween(double minPrice, double maxPrice);
        
        @Query("SELECT p FROM Product p WHERE (LOWER(p.name) LIKE LOWER(CONCAT('%',:keyword,'%'))"+
        "OR LOWER(p.description) LIKE LOWER(CONCAT('%',:keyword,'%'))) AND p.isAvailable=true")
        Page<Product> searchProducts(@Param("keyword") String keyword, Pageable pageable);
        
        @Query("UPDATE Product p SET p.stockQuantity=p.stockQuantity+:quantity WHERE p.id=:productId")
        @Modifying
        int increaseStock(@Param("productId") Long productId,@Param("quantity") Integer quantity);
        
        @Query("UPDATE Product p SET p.stockQuantity=p.stockQuantity-:quantity WHERE p.id=:productId AND p.stockQuantity>=:quantity")
        @Modifying
        int decreaseStock(@Param("productId") Long productId,@Param("quantity") Integer quantity);
        
        @Query("SELECT p FROM Product p where p.stockQuantity<=:threshold AND p.isAvailable=true")
        List<Product> findLowStockProdcuts(@Param("threshold") Integer threshold);
}
