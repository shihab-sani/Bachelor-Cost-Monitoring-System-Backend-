package bachelor.costmonitoring.system.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "utility_items")
public class UtilityItems extends BaseEntity {
    @Column(name = "month_id", nullable = false)
    private UUID monthId;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "split_type", nullable = false, length = 20)
    private SplitType splitType;

    @Column(name = "fixed_per_person", precision = 12, scale = 2)
    private BigDecimal fixedPerPerson;
}
