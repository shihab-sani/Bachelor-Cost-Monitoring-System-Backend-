package bachelor.costmonitoring.system.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "bazar_items")
public class BazarItem extends BaseEntity {
    @Column(name = "month_id", nullable = false)
    private UUID monthId;

    @Column(name = "member_id", nullable = false)
    private UUID memberId;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Column(name = "item_name", nullable = false, length = 200)
    private String itemName;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
}
