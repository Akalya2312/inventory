package inventory.service;

import inventory.entity.Product;

import java.util.List;
import java.util.Map;

public interface ProductService {
    Product addProduct(Product product);

    List<Product> getAllProducts();

    Product getProductById(Long id);

    Product updateProduct(Long id, Product product);

    void deleteProduct(Long id);

    List<Product> lowStockProducts();

    List<Product> sortByPrice();

    Product search(Long id);

    List<Map<String, Object>> inventoryValueReport();
    int[][] productStockMatrix();
    List<Map<String, Object>> checkReorderStatus();

    void saveProductsToFileThread();
    void generateReportExecutor();
}