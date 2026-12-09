package com.agentgate.admin.application;

import com.agentgate.admin.domain.AdminAccount;
import java.util.Optional;
import java.util.UUID;

public interface AdminAccountStore {
    AdminAccount save(AdminAccount account);
    Optional<AdminAccount> findById(UUID id);
    Optional<AdminAccount> findByUsername(String username);
    Optional<AdminAccount> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
