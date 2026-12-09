package com.agentgate.admin.infrastructure;

import com.agentgate.admin.domain.AdminInvitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface AdminInvitationRepository
        extends JpaRepository<AdminInvitation, UUID> {

    Optional<AdminInvitation> findByTokenHash(String tokenHash);

    boolean existsByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select invitation from AdminInvitation invitation where invitation.id = :id")
    Optional<AdminInvitation> findByIdForUpdate(@Param("id") UUID id);
}
