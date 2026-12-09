package com.agentgate.admin.infrastructure;

import com.agentgate.admin.application.AdminInvitationStore;
import com.agentgate.admin.domain.AdminInvitation;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AdminInvitationStoreAdapter implements AdminInvitationStore {

    private final AdminInvitationRepository repository;

    public AdminInvitationStoreAdapter(AdminInvitationRepository repository) {
        this.repository = repository;
    }

    @Override
    public AdminInvitation save(AdminInvitation invitation) {
        return repository.save(invitation);
    }

    @Override
    public Optional<AdminInvitation> findById(UUID id) {
        return repository.findById(id);
    }

    @Override
    public Optional<AdminInvitation> findByTokenHash(String tokenHash) {
        return repository.findByTokenHash(tokenHash);
    }

    @Override
    public Optional<AdminInvitation> findByIdForUpdate(UUID id) {
        return repository.findByIdForUpdate(id);
    }

    @Override
    public boolean existsByTokenHash(String tokenHash) {
        return repository.existsByTokenHash(tokenHash);
    }
}
