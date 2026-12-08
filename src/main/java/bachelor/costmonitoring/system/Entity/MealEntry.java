package bachelor.costmonitoring.system.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "meal_entries", uniqueConstraints = @UniqueConstraint(columnNames = {"month_id", "member_id", "entry_date"}))
public class MealEntry extends BaseEntity {
    @Column(name = "month_id", nullable = false)
    private UUID monthId;

    @Column(name = "member_id", nullable = false)
    private UUID memberId;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Integer> mealCounts = new HashMap<>();
}
