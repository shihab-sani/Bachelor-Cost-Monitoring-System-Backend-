package bachelor.costmonitoring.system.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "meal_types")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class MealType extends BaseEntity {
    @Column(nullable = false)
    private UUID houseId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private int sortOrder = 0;

}
