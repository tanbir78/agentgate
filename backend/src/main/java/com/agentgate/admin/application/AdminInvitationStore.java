package com.agentgate.admin.application;

import com.agentgate.admin.domain.AdminInvitation;
import java.util.Optional;
import java.util.UUID;

public interface AdminInvitationStore {
    AdminInvitation save(AdminInvitation invitation);
    Optional<AdminInvitation> findById(UUID id);
    Optional<AdminInvitation> findByTokenHash(String tokenHash);
    Optional<AdminInvitation> findByIdForUpdate(UUID id);
    boolean existsByTokenHash(String tokenHash);
}
