package ra.edu.ptit_cntt2_it210_session14_btth.model.entity;


import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Wallet {
    @Id
    private Long customerId;
    private String ownerName;
    private Double balance;

    @OneToMany(mappedBy = "wallet", fetch = FetchType.LAZY)
    private List<TransactionHistory> histories;
}
