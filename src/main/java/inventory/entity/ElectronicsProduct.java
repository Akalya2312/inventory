package inventory.entity;

import jakarta.persistence.Entity;

@Entity
public class ElectronicsProduct extends Product {
    @Override
    public int reorderLevel() {
        return 5; // reorder early (expensive items)
    }

}