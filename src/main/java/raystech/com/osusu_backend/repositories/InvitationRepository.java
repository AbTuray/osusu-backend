package raystech.com.osusu_backend.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import raystech.com.osusu_backend.models.Invitations;
import raystech.com.osusu_backend.models.InvitationStatus;

import java.time.Instant;
import java.util.Optional;

public interface InvitationRepository extends JpaRepository<Invitations, Long> {

    @Query("select i.group.id from Invitations i where i.codeHash = :hash")
    Optional<Long> findGroupIdByCodeHash(@Param("hash") String hash);

    Optional<Invitations> findByCodeHash(String codeHash);

    Optional<Invitations> findByIdAndGroup_Id(Long id, Long groupId);

    Page<Invitations> findByGroup_Id(Long groupId, Pageable pageable);

    Page<Invitations> findByGroup_IdAndStatus(Long groupId, InvitationStatus status, Pageable pageable);

    boolean existsByGroup_IdAndPhoneNumberAndStatusAndExpiresAtAfter(
            Long groupId, String phoneNumber, InvitationStatus status, Instant now);
}
