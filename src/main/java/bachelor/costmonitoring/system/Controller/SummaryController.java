package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.DTOs.MonthSummaryDtos;
import bachelor.costmonitoring.system.Entity.BillingMonth;
import bachelor.costmonitoring.system.Services.BillingMonthService;
import bachelor.costmonitoring.system.Services.MonthSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/months/{monthId}/summary")
@RequiredArgsConstructor
public class SummaryController {
    private final BillingMonthService monthService;
    private final MonthSummaryService summaryService;

    @GetMapping
    public MonthSummaryDtos.MonthSummaryDto get(@PathVariable UUID monthId) {
        BillingMonth m = monthService.require(monthId);
        return summaryService.forMonth(m);
    }
}
