package raystech.com.osusu_backend.repositories;

import org.springframework.data.repository.Repository;
import raystech.com.osusu_backend.models.Roles;
import raystech.com.osusu_backend.models.UserRoles;

public interface UserRoleRepository extends Repository<UserRoles, Long> {
    boolean existsByUser_IdAndRole(Long userId, Roles role);
}
