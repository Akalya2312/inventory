package inventory.service;

import inventory.entity.Product;
import inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;

import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final SearchService searchService;
    private final SortService sortService;

    private final ExecutorService executorService =
            Executors.newFixedThreadPool(3);
    private final CompletionService<String> completionService =
            new ExecutorCompletionService<>(executorService);

    // ---------------- CRUD ----------------

    public Product addProduct(Product product) {

        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {

        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not Found"));
    }

    public Product updateProduct(Long id, Product product) {
        Product p = getProductById(id);
        p.setProductName(product.getProductName());
        p.setPrice(product.getPrice());
        p.setQuantity(product.getQuantity());
        return productRepository.save(p);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // ---------------- LOW STOCK ----------------

    public List<Product> lowStockProducts() {
        return productRepository.findAll()
                .stream()
                .filter(p -> p.getQuantity() < 5)
                .toList();
    }

    // ---------------- SORT ----------------

    public List<Product> sortByPrice() {

        return sortService.bubbleSortByPrice(productRepository.findAll());
    }

    // ---------------- SEARCH ----------------

    public Product search(Long id) {

        return searchService.linearSearch(productRepository.findAll(), id);
    }

    // ---------------- 1D ARRAY LOGIC ----------------

    public List<Map<String, Object>> inventoryValueReport() {

        List<Product> products = productRepository.findAll();

        List<Map<String, Object>> result = new ArrayList<>();

        int[] values = new int[products.size()];

        for (int i = 0; i < products.size(); i++) {

            Product p = products.get(i);

            values[i] = p.getQuantity() * p.getPrice().intValue();

            Map<String, Object> map = new HashMap<>();
            map.put("productName", p.getProductName());
            map.put("inventoryValue", values[i]);

            result.add(map);
        }

        return result;
    }

    // ---------------- 2D ARRAY LOGIC ----------------

    public int[][] productStockMatrix() {

        List<Product> products = productRepository.findAll();

        int[][] matrix = new int[products.size()][2];

        String[] names = new String[products.size()];

        for (int i = 0; i < products.size(); i++) {

            Product p = products.get(i);

            names[i] = p.getProductName();

            matrix[i][0] = p.getProductId().intValue();
            matrix[i][1] = p.getQuantity();
        }

        return matrix;
    }

    public List<Map<String, Object>> checkReorderStatus() {

            List<Product> products = productRepository.findAll();

            List<Map<String, Object>> result = new ArrayList<>();

            for (Product p : products) {

                Map<String, Object> map = new HashMap<>();
                map.put("productId", p.getProductId());
                map.put("productName", p.getProductName());

                String status =
                        (p.getQuantity() <= p.reorderLevel())
                                ? "REORDER REQUIRED"
                                : "STOCK OK";

                map.put("status", status);

                result.add(map);
            }

            return result;

    }

    @Override
    public void generateReportExecutor() {

        // TASK 1
        completionService.submit(() -> {

            generateInventoryReport();

            return "Inventory Report Completed";
        });

        // TASK 2
        completionService.submit(() -> {

            generateLowStockReport();

            return "Low Stock Report Completed";
        });

        // TASK 3
        completionService.submit(() -> {

            generateStockMatrixReport();

            return "Stock Matrix Report Completed";
        });

        // COLLECT COMPLETED TASKS
        for (int i = 0; i < 3; i++) {

            try {

                Future<String> future =
                        completionService.take();

                System.out.println(future.get());

            } catch (Exception e) {

                System.out.println(
                        "Task Error: " + e.getMessage()
                );
            }
        }
    }
    // ---------------- INVENTORY REPORT ----------------

    private void generateInventoryReport() {

        List<Product> products = productRepository.findAll();

        try (FileWriter fw = new FileWriter("inventory_report.txt")) {

            fw.write("===== INVENTORY REPORT =====\n\n");

            Iterator<Product> iterator = products.iterator();

            while (iterator.hasNext()) {
                Product p = iterator.next();

                fw.write(
                        p.getProductId() + " | " +
                                p.getProductName() + " | " +
                                p.getQuantity() + " | " +
                                p.getPrice() + "\n"
                );
            }

            fw.write("\nReport Completed");

        } catch (IOException e) {
            System.out.println("Inventory Report Error: " + e.getMessage());
        }
    }

    // ---------------- LOW STOCK REPORT ----------------

    private void generateLowStockReport() {

        List<Product> products = productRepository.findAll();

        try (FileWriter fw = new FileWriter("low_stock_report.txt")) {

            fw.write("===== LOW STOCK REPORT =====\n\n");

            for (Product p : products) {

                if (p.getQuantity() < 5) {

                    fw.write(
                            p.getProductId() + " | " +
                                    p.getProductName() + " | " +
                                    p.getQuantity() + "\n"
                    );
                }
            }

            fw.write("\nReport Completed");

        } catch (IOException e) {
            System.out.println("Low Stock Report Error: " + e.getMessage());
        }
    }

    // ---------------- STOCK MATRIX REPORT ----------------

    private void generateStockMatrixReport() {

        List<Product> products = productRepository.findAll();

        try (FileWriter fw = new FileWriter("stock_matrix_report.txt")) {

            fw.write("===== STOCK MATRIX REPORT =====\n\n");
            fw.write("ProductID | Quantity\n");

            for (Product p : products) {
                fw.write(p.getProductId() + " | " + p.getQuantity() + "\n");
            }

            fw.write("\nReport Completed");

        } catch (IOException e) {
            System.out.println("Stock Matrix Report Error: " + e.getMessage());
        }
    }

    // ---------------- SAVE PRODUCTS FILE THREAD ----------------

    @Override
    public void saveProductsToFileThread() {

        Thread thread = new Thread(() -> {

            List<Product> products = productRepository.findAll();

            try (FileWriter fw = new FileWriter("products.txt")) {

                for (Product p : products) {

                    fw.write(
                            p.getProductId() + "," +
                                    p.getProductName() + "," +
                                    p.getQuantity() + "," +
                                    p.getPrice() + "\n"
                    );
                }

                System.out.println("Products file saved successfully");

            } catch (IOException e) {
                System.out.println("File Error: " + e.getMessage());
            }
        });

        thread.start();
    }
}



