package bachelor.costmonitoring.system.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "billing_months")
public class BillingMonth extends BaseEntity {
    @Column(name = "house_id", nullable = false)
    private UUID houseId;

    @Column(nullable = false)
    private int year;

    @Column(nullable = false)
    private int month;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MonthStatus status = MonthStatus.OPEN;

    @Column(name = "closed_by")
    private UUID closedBy;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "house_rent", nullable = false, precision = 12, scale = 2)
    private BigDecimal houseRent = BigDecimal.ZERO;
}
