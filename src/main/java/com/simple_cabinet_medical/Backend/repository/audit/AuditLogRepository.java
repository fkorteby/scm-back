package com.simple_cabinet_medical.Backend.repository.audit;

import com.simple_cabinet_medical.Backend.model.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AuditLogRepository
        extends MongoRepository<AuditLog, String>, AuditLogRepositoryCustom {

    Optional<AuditLog> findFirstByClientIdAndActionTypeAndSuccessOrderByTimestampDesc(
            Long clientId, AuditLog.ActionType actionType, boolean success);

    Optional<AuditLog> findFirstByClientIdAndEntityTypeIgnoreCaseAndActionTypeAndSuccessOrderByTimestampDesc(
            Long clientId, String entityType, AuditLog.ActionType actionType, boolean success);
}
