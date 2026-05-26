package inventory.controller;

import inventory.entity.Product;
import inventory.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping
    public Product add(@RequestBody Product p) {
        return productService.addProduct(p);
    }

    @GetMapping
    public List<Product> getAll() {
        return productService.getAllProducts();
    }

    @GetMapping("/search/{id}")
    public Product search(@PathVariable Long id) {
        return productService.search(id);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product p) {
        return productService.updateProduct(id, p);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "Product deleted successfully with id: " + id;
    }

    @GetMapping("/low-stock")
    public List<Product> lowStock() {
        return productService.lowStockProducts();
    }

    @GetMapping("/sort")
    public List<Product> sort() {
        return productService.sortByPrice();
    }

    @GetMapping("/inventory-value")
    public List<Map<String, Object>> inventoryValue() {
        return productService.inventoryValueReport();
    }

    @GetMapping("/stock-matrix")
    public int[][] matrix() {
       return  productService.productStockMatrix();
    }
    @GetMapping("/reorder-status")
    public List<Map<String, Object>> reorderStatus() {
        return productService.checkReorderStatus();
    }

    @GetMapping("/thread-report")
    public void thread() {
        productService.saveProductsToFileThread();
    }

    @GetMapping("/executor-report")
    public void executor() {
        productService.generateReportExecutor();
    }
}