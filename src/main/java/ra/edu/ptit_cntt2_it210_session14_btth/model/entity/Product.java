package ra.edu.ptit_cntt2_it210_session14_btth.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;
    private String productName;
    private double price;
    private int stock;

    @ManyToOne
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;
}
