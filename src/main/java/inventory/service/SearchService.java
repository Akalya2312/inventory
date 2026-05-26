package inventory.service;

import inventory.entity.Product;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchService {
    public Product linearSearch(List<Product> products, Long id) {
        for (Product p : products) {
            if (p.getProductId().equals(id)) {
                return p;
            }
        }
        return null;
    }
}