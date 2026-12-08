package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.Entity.House;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Repositories.HouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HouseService {
    private final HouseRepository repo;

    /** Returns the "current" house. Single-house deployment: first house. */
    public House currentHouse() {
        return repo.findFirstByOrderByCreatedAtAsc()
                .orElseThrow(() -> ApiException.notFound("No house configured"));
    }

    public House require(UUID id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("House not found"));
    }
}
