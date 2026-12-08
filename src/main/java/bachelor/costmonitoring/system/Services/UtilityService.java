package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.DTOs.UtilityDtos;
import bachelor.costmonitoring.system.Entity.Action;
import bachelor.costmonitoring.system.Entity.SplitType;
import bachelor.costmonitoring.system.Entity.UtilityItems;
import bachelor.costmonitoring.system.Entity.UtilitySplit;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Repositories.UtilityItemRepository;
import bachelor.costmonitoring.system.Repositories.UtilitySplitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UtilityService {
    private final UtilityItemRepository repo;
    private final UtilitySplitRepository splitRepo;
    private final BillingMonthService monthService;
    private final AuditService audit;

    public List<UtilityItems> list(UUID monthId) {
        monthService.require(monthId);
        return repo.findByMonthId(monthId);
    }

    public List<UtilitySplit> splitsFor(UUID utilityItemId) {
        return splitRepo.findByUtilityItemId(utilityItemId);
    }

    @Transactional
    public UtilityItems create(UUID monthId, UtilityDtos.CreateUtilityRequest req) {
        monthService.requireOpen(monthId);
        if (req.splitType() == SplitType.FIXED && req.fixedPerPerson() == null) {
            throw ApiException.badRequest("fixedPerPerson required for FIXED split");
        }
        if (req.splitType() == SplitType.CUSTOM && (req.customShares() == null || req.customShares().isEmpty())) {
            throw ApiException.badRequest("customShares required for CUSTOM split");
        }
        UtilityItems u = new UtilityItems();
        u.setMonthId(monthId);
        u.setName(req.name());
        u.setAmount(req.amount());
        u.setSplitType(req.splitType());
        u.setFixedPerPerson(req.splitType() == SplitType.FIXED ? req.fixedPerPerson() : null);
        UtilityItems saved = repo.save(u);
        if (req.splitType() == SplitType.CUSTOM) {
            for (Map.Entry<UUID, BigDecimal> e : req.customShares().entrySet()) {
                UtilitySplit s = new UtilitySplit();
                s.setUtilityItemId(saved.getId());
                s.setMemberId(e.getKey());
                s.setAmount(e.getValue());
                splitRepo.save(s);
            }
        }
        audit.log(Action.CREATE, "UtilityItem", saved.getId().toString(),
                "Added utility " + saved.getName() + " ৳" + saved.getAmount(), null, saved.getName());
        return saved;
    }

    @Transactional
    public void delete(UUID id) {
        UtilityItems u = repo.findById(id).orElseThrow(() -> ApiException.notFound("Utility not found"));
        monthService.requireOpen(u.getMonthId());
        repo.delete(u);
        audit.log(Action.DELETE, "UtilityItem", id.toString(),
                "Deleted utility " + u.getName(), u.getName(), null);
    }
}
