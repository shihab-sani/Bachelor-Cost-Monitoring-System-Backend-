package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.DTOs.BillingDtos;
import bachelor.costmonitoring.system.Mapper.BillingMapper;
import bachelor.costmonitoring.system.Services.BillingMonthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/months")
@RequiredArgsConstructor
public class BillingMonthController {
    private final BillingMonthService service;
    private final BillingMapper billingMapper;

    @GetMapping
    public List<BillingDtos.MonthDto> list() {
        return service.list().stream().map(m -> {
            String status = service.getCalculatedStatus(m);
            return new BillingDtos.MonthDto(m.getId(), m.getYear(), m.getMonth(), status, m.getClosedAt(), m.getHouseRent());
        }).toList();
    }

    @PostMapping
    @PreAuthorize("@perm.can(authentication, 'MONTH_CLOSE') or @perm.isAdmin(authentication)")
    public BillingDtos.MonthDto create(@Valid @RequestBody BillingDtos.CreateMonthRequest req) {
        return billingMapper.toDto(service.create(req.year(), req.month()));
    }

    @PutMapping("/{id}/house-rent")
    @PreAuthorize("@perm.can(authentication, 'UTILITY_EDIT') or @perm.isAdmin(authentication)")
    public BillingDtos.MonthDto updateHouseRent(@PathVariable UUID id, @Valid @RequestBody BillingDtos.UpdateHouseRentRequest req) {
        return billingMapper.toDto(service.updateHouseRent(id, req.houseRent()));
    }
}
