package bachelor.costmonitoring.system.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "members")
public class Member extends BaseEntity{
    @Column(name = "house_id", nullable = false)
    private UUID houseId;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "user_id")
    private UUID userId;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "meal_preference", length = 20, nullable = false)
    private String mealPreference = "NONE"; // DEFAULT, CUSTOM, NONE

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_meal_counts", columnDefinition = "jsonb")
    private Map<String, Integer> customMealCounts = new HashMap<>();

}
