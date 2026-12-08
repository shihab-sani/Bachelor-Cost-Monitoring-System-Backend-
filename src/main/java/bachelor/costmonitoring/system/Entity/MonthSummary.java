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
@Table(name = "month_summaries",
        uniqueConstraints = @UniqueConstraint(columnNames = {"month_id", "member_id"}))
public class MonthSummary {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "month_id", nullable = false)
    private UUID monthId;

    @Column(name = "member_id", nullable = false)
    private UUID memberId;

    @Column(nullable = false)
    private int meals;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal bazar;

    @Column(name = "meal_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal mealCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal remaining;

    @Column(name = "utility_share", nullable = false, precision = 12, scale = 2)
    private BigDecimal utilityShare;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal payable;

    @Column(name = "per_meal_rate", nullable = false, precision = 12, scale = 4)
    private BigDecimal perMealRate;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
