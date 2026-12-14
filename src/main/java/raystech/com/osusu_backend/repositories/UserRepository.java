package raystech.com.osusu_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import raystech.com.osusu_backend.models.Users;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Users, Long> {

    Page<Users> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String fullName, String email, Pageable pageable);

    Optional<Users> findByEmailIgnoreCase(String email);

    Optional<Users> findByPhoneNumber(String phoneNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);
}
