package bachelor.costmonitoring.system.Controller;

import bachelor.costmonitoring.system.DTOs.MemberDtos;
import bachelor.costmonitoring.system.Entity.Member;
import bachelor.costmonitoring.system.Mapper.MemberMapper;
import bachelor.costmonitoring.system.Repositories.MemberRepository;
import bachelor.costmonitoring.system.Services.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService service;
    private final MemberMapper memberMapper;
    private final MemberRepository memberRepo;

    @GetMapping
    public List<MemberDtos.MemberDto> list() {
        return service.list().stream().map(memberMapper::toDto).toList();
    }

    @PostMapping
    @PreAuthorize("@perm.isAdmin(authentication)")
    public MemberDtos.MemberDto create(@Valid @RequestBody MemberDtos.CreateMemberRequest req) {
        return memberMapper.toDto(service.create(req.name(), req.userId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@perm.can(authentication, 'MEAL_EDIT') or @perm.isAdmin(authentication)")
    public MemberDtos.MemberDto update(@PathVariable UUID id, @Valid @RequestBody MemberDtos.UpdateMemberRequest req) {
        return memberMapper.toDto(service.update(id, req.name(), req.active(), req.userId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@perm.isAdmin(authentication)")
    public void delete(@PathVariable UUID id) {
        service.deactivate(id);
    }

    @PatchMapping("/{id}/preference")
    @PreAuthorize("@perm.isAdmin(authentication) or @perm.can(authentication, 'MEAL_EDIT')")
    public void updatePreference(@PathVariable UUID id, @RequestBody MemberDtos.UpdatePreferenceRequest req) {
        Member member = service.require(id);
        member.setMealPreference(req.mealPreference());
        if (req.customMealCounts() != null) {
            member.setCustomMealCounts(req.customMealCounts());
        }
        memberRepo.save(member);
    }
}
