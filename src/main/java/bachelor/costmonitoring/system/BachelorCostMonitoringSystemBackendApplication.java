package bachelor.costmonitoring.system;

import bachelor.costmonitoring.system.Entity.House;
import bachelor.costmonitoring.system.Entity.MealType;
import bachelor.costmonitoring.system.Repositories.HouseRepository;
import bachelor.costmonitoring.system.Repositories.MealTypeRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class BachelorCostMonitoringSystemBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BachelorCostMonitoringSystemBackendApplication.class, args);
    }

    @Bean
    public ApplicationRunner initDefaultMealTypes(MealTypeRepository mealTypeRepo, HouseRepository houseRepo) {
        return args -> {
            for (House house : houseRepo.findAll()) {
                if (mealTypeRepo.findByHouseIdAndActiveTrueOrderBySortOrderAsc(house.getId()).isEmpty()) {
                    MealType lunch = new MealType();
                    lunch.setHouseId(house.getId());
                    lunch.setName("Lunch");
                    lunch.setSortOrder(0);
                    mealTypeRepo.save(lunch);

                    MealType dinner = new MealType();
                    dinner.setHouseId(house.getId());
                    dinner.setName("Dinner");
                    dinner.setSortOrder(1);
                    mealTypeRepo.save(dinner);
                }
            }
        };
    }

}
