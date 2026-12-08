package bachelor.costmonitoring.system.DTOs;

import java.util.UUID;

public final class AuditDtos {
    public record AuditDto(UUID id, UUID userId, String userName, String action,
                           String entityType, String entityId, String description,
                           java.time.Instant createdAt) {}
}
