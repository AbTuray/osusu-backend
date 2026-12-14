package raystech.com.osusu_backend.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import raystech.com.osusu_backend.models.OsusuGroups;
import raystech.com.osusu_backend.models.GroupStatus;

import java.util.Optional;

public interface OsusuGroupRepository extends JpaRepository<OsusuGroups, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from OsusuGroups g where g.id = :id")
    Optional<OsusuGroups> findByIdForUpdate(@Param("id") Long id);

    Page<OsusuGroups> findByMaster_Id(Long masterId, Pageable pageable);

    Page<OsusuGroups> findByStatus(GroupStatus status, Pageable pageable);

    Optional<OsusuGroups> findByIdAndMaster_Id(Long id, Long masterId);
}
