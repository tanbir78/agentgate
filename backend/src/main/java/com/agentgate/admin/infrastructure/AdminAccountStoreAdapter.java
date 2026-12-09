package com.agentgate.admin.infrastructure;

import com.agentgate.admin.application.AdminAccountStore;
import com.agentgate.admin.domain.AdminAccount;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AdminAccountStoreAdapter implements AdminAccountStore {

    private final AdminAccountRepository repository;

    public AdminAccountStoreAdapter(AdminAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public AdminAccount save(AdminAccount account) {
        return repository.save(account);
    }

    @Override
    public Optional<AdminAccount> findById(UUID id) {
        return repository.findById(id);
    }

    @Override
    public Optional<AdminAccount> findByUsername(String username) {
        return repository.findByUsername(username);
    }

    @Override
    public Optional<AdminAccount> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return repository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }
}
