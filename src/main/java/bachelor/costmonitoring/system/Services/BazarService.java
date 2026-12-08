package bachelor.costmonitoring.system.Services;

import bachelor.costmonitoring.system.DTOs.BazarDtos;
import bachelor.costmonitoring.system.Entity.Action;
import bachelor.costmonitoring.system.Entity.BazarItem;
import bachelor.costmonitoring.system.Entity.Member;
import bachelor.costmonitoring.system.ExceptionHandler.ApiException;
import bachelor.costmonitoring.system.Repositories.BazarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BazarService {
    private final BazarRepository repo;
    private final BillingMonthService monthService;
    private final MemberService memberService;
    private final AuditService audit;

    public List<BazarItem> list(UUID monthId) {
        monthService.require(monthId);
        return repo.findByMonthIdOrderByEntryDateDesc(monthId);
    }

    @Transactional
    public BazarItem create(UUID monthId, BazarDtos.CreateBazarRequest req) {
        monthService.requireOpen(monthId);
        Member m = memberService.require(req.memberId());
        BazarItem b = new BazarItem();
        b.setMonthId(monthId);
        b.setMemberId(req.memberId());
        b.setEntryDate(req.date());
        b.setItemName(req.itemName());
        b.setPrice(req.price());
        BazarItem saved = repo.save(b);
        audit.log(Action.CREATE, "BazarItem", saved.getId().toString(),
                m.getName() + " added " + saved.getItemName() + " ৳" + saved.getPrice(),
                null, saved.getItemName());
        return saved;
    }

    @Transactional
    public void delete(UUID id) {
        BazarItem b = repo.findById(id).orElseThrow(() -> ApiException.notFound("Bazar item not found"));
        monthService.requireOpen(b.getMonthId());
        repo.delete(b);
        audit.log(Action.DELETE, "BazarItem", id.toString(),
                "Deleted bazar " + b.getItemName(), b.getItemName(), null);
    }
}
