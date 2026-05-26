package inventory.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class GroceryProduct extends Product {
    private String unit;

    @Override
    public int reorderLevel() {
        return 20; // fast moving items
    }
}