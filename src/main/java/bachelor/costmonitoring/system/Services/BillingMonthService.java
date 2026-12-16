package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.Common.CurrentUser;
import bachelor.costmonitoring.system.Entity.*;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Repositories.BillingMonthRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BillingMonthService {
    private final BillingMonthRepository repo;
    private final HouseService houseService;
    private final AuditService audit;
    private final MonthSummaryService summaryService;

    public List<BillingMonth> list() {
        return repo.findByHouseIdOrderByYearDescMonthDesc(houseService.currentHouse().getId());
    }

    public BillingMonth require(UUID id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Month not found"));
    }

    public String getCalculatedStatus(BillingMonth month) {
        LocalDate today = LocalDate.now();
        LocalDate inactiveDate = YearMonth.of(month.getYear(), month.getMonth()).atEndOfMonth().plusDays(10);
        return today.isAfter(inactiveDate) ? "INACTIVE" : "ACTIVE";
    }

    public BillingMonth requireOpen(UUID id) {
        BillingMonth m = require(id);
        if ("INACTIVE".equals(getCalculatedStatus(m))) {
            User user = CurrentUser.require();
            if (user.getRole() != Role.ADMIN) {
                throw ApiException.conflict("This month is inactive. Only admin can edit.");
            }
        }
        return m;
    }

    @Transactional
    public BillingMonth updateHouseRent(UUID id, BigDecimal amount) {
        BillingMonth m = require(id);
        BigDecimal old = m.getHouseRent() != null ? m.getHouseRent() : BigDecimal.ZERO;
        m.setHouseRent(amount);
        BillingMonth saved = repo.save(m);
        audit.log(Action.UPDATE, "BillingMonth", id.toString(),
                "Updated house rent for " + m.getYear() + "-" + m.getMonth(),
                old, amount);
        return saved;
    }

    @Transactional
    public BillingMonth create(int year, int month) {
        UUID house = houseService.currentHouse().getId();
        repo.findByHouseIdAndYearAndMonth(house, year, month).ifPresent(m -> {
            throw ApiException.conflict("Month already exists");
        });
        BillingMonth m = new BillingMonth();
        m.setHouseId(house);
        m.setYear(year);
        m.setMonth(month);
        BillingMonth saved = repo.save(m);
        audit.log(Action.CREATE, "BillingMonth", saved.getId().toString(),
                "Created month " + year + "-" + month, null, null);
        return saved;
    }
}
