package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.DTOs.MealEntryDtos;
import bachelor.costmonitoring.system.Entity.*;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Repositories.MealEntryRepository;
import bachelor.costmonitoring.system.Repositories.MealTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MealService {
    private final MealEntryRepository repo;
    private final BillingMonthService monthService;
    private final MemberService memberService;
    private final AuditService audit;
    private final MealTypeRepository mealTypeRepo; // <-- INJECT THIS

    public List<MealEntry> list(UUID monthId) {
        monthService.require(monthId);
        return repo.findByMonthId(monthId);
    }

    @Transactional
    public void ensureGrid(UUID monthId) {
        BillingMonth month = monthService.require(monthId);
        YearMonth ym = YearMonth.of(month.getYear(), month.getMonth());
        LocalDate today = LocalDate.now(); // <-- ADD THIS
        List<Member> members = memberService.list().stream().filter(Member::isActive).toList();
        List<MealType> activeTypes = mealTypeRepo.findByHouseIdAndActiveTrueOrderBySortOrderAsc(month.getHouseId());

        for (Member member : members) {
            for (int d = 1; d <= ym.lengthOfMonth(); d++) {
                LocalDate date = ym.atDay(d);
                if (repo.findByMonthIdAndMemberIdAndEntryDate(monthId, member.getId(), date).isEmpty()) {
                    MealEntry e = new MealEntry();
                    e.setMonthId(monthId);
                    e.setMemberId(member.getId());
                    e.setEntryDate(date);

                    Map<String, Integer> initialCounts = new HashMap<>();

                    // ONLY apply preferences to today and future days
                    if (!date.isBefore(today)) {
                        if ("DEFAULT".equals(member.getMealPreference())) {
                            for (MealType t : activeTypes) initialCounts.put(t.getId().toString(), 1);
                        } else if ("CUSTOM".equals(member.getMealPreference()) && member.getCustomMealCounts() != null) {
                            initialCounts.putAll(member.getCustomMealCounts());
                        }
                    }

                    e.setMealCounts(initialCounts);
                    repo.save(e);
                }
            }
        }
    }

    @Transactional
    public MealEntry update(MealEntryDtos.UpdateMealRequest req) {
        monthService.requireOpen(req.monthId());
        MealEntry e = repo.findById(req.id())
                .orElseThrow(() -> ApiException.notFound("Meal entry not found"));
        if (!e.getMonthId().equals(req.monthId())) {
            throw ApiException.badRequest("Month mismatch");
        }

        Map<String, Integer> oldCounts = e.getMealCounts() != null ? e.getMealCounts() : new HashMap<>();
        Map<String, Integer> newCounts = req.mealCounts() != null ? req.mealCounts() : new HashMap<>();

        e.setMealCounts(newCounts);
        MealEntry saved = repo.save(e);

        audit.log(Action.UPDATE, "MealEntry", saved.getId().toString(),
                "Meal on " + saved.getEntryDate() + " updated",
                oldCounts, saved.getMealCounts());

        return saved;
    }
}
