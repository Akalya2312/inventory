package inventory.service;

import inventory.entity.Product;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SortService {
    int j;
    public List<Product> bubbleSortByPrice(List<Product> products) {
        for (int i = 0; i < products.size()- 1; i++) {
            for (j = 0; j < products.size() - i - 1; j++) {
                if (products.get(j).getPrice() > products.get(j +
                        1).getPrice()) {
                    Product temp = products.get(j);
                    products.set(j, products.get(j + 1));
                    products.set(j + 1, temp);
                }
            }
        }
return products;
}
        }