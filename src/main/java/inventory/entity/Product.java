package inventory.entity;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "type",
        visible = true

        )
@JsonSubTypes({
        @JsonSubTypes.Type(value = ElectronicsProduct.class, name = "electronics"),
        @JsonSubTypes.Type(value = GroceryProduct.class, name = "grocery")
})


@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public abstract class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;
    private String productName;
    private Integer quantity;
    private Double price;
    private String category;

public abstract int reorderLevel();
}