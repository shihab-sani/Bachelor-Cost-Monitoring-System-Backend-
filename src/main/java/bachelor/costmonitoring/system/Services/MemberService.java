package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.Entity.Action;
import bachelor.costmonitoring.system.Entity.MealEntry;
import bachelor.costmonitoring.system.Entity.MealType;
import bachelor.costmonitoring.system.Entity.Member;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Repositories.MealEntryRepository;
import bachelor.costmonitoring.system.Repositories.MealTypeRepository;
import bachelor.costmonitoring.system.Repositories.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository repo;
    private final HouseService houseService;
    private final AuditService audit;
    private final MealEntryRepository mealEntryRepo;
    private final MealTypeRepository mealTypeRepo;

    public List<Member> list() {
        return repo.findByHouseIdOrderByNameAsc(houseService.currentHouse().getId());
    }

    public Member require(UUID id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Member not found"));
    }

    @Transactional
    public Member create(String name, UUID userId) {
        Member m = new Member();
        m.setHouseId(houseService.currentHouse().getId());
        m.setName(name);
        m.setUserId(userId);
        Member saved = repo.save(m);
        audit.log(Action.CREATE, "Member", saved.getId().toString(),
                "Added member " + name, null, name);
        return saved;
    }

    @Transactional
    public Member update(UUID id, String name, Boolean active, UUID userId) {
        Member m = require(id);
        String old = m.getName() + " active=" + m.isActive();
        m.setName(name);
        if (active != null) m.setActive(active);
        if (userId != null) m.setUserId(userId);
        Member saved = repo.save(m);
        audit.log(Action.UPDATE, "Member", id.toString(),
                "Updated member " + name, old, name + " active=" + m.isActive());
        return saved;
    }

    @Transactional
    public void updatePreference(UUID memberId, String preference, Map<String, Integer> customCounts) {
        Member member = require(memberId);
        member.setMealPreference(preference);
        if (customCounts != null) {
            member.setCustomMealCounts(customCounts);
        }
        repo.save(member);

        // Sync today and future days in the current month
        LocalDate today = LocalDate.now();
        UUID houseId = member.getHouseId();
        List<MealType> activeTypes = mealTypeRepo
                .findByHouseIdAndActiveTrueOrderBySortOrderAsc(houseId);

        List<MealEntry> entries = mealEntryRepo.findByMemberIdAndEntryDateGreaterThanEqual(memberId, today);
        for (MealEntry entry : entries) {
            Map<String, Integer> next = new HashMap<>();
            if ("DEFAULT".equals(preference)) {
                for (MealType t : activeTypes) {
                    next.put(t.getId().toString(), 1);
                }
            } else if ("CUSTOM".equals(preference)) {
                if (customCounts != null && !customCounts.isEmpty()) {
                    next.putAll(customCounts);
                } else if (entry.getMealCounts() != null) {
                    next.putAll(entry.getMealCounts());
                }
            } // NONE -> empty map (all 0)
            entry.setMealCounts(next);
            mealEntryRepo.save(entry);
        }
    }

    @Transactional
    public void deactivate(UUID id) {
        Member m = require(id);
        m.setActive(false);
        repo.save(m);
        audit.log(Action.DELETE, "Member", id.toString(), "Deactivated member " + m.getName(), m.getName(), null);
    }
}
