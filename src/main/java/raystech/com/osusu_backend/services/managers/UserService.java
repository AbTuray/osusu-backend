package raystech.com.osusu_backend.services.managers;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.dtos.RegisterRequest;
import raystech.com.osusu_backend.dtos.UserResponse;
import raystech.com.osusu_backend.exceptions.DuplicateUserException;
import raystech.com.osusu_backend.models.Users;
import raystech.com.osusu_backend.repositories.UserRepository;
import raystech.com.osusu_backend.services.UserServiceInterface;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@Validated
public class UserService implements UserServiceInterface {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.getEmail().strip().toLowerCase(Locale.ROOT);
        String phoneNumber = request.getPhoneNumber();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateUserException("Email is already registered");
        }
        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateUserException("Phone number is already registered");
        }

        // BCrypt's limit is measured in bytes, not Java characters.
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 UTF-8 bytes");
        }

        Users user = new Users();
        user.setFullName(request.getFullName().strip());
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        Users savedUser = userRepository.save(user);
        return new UserResponse(savedUser.getId(), savedUser.getFullName(),
                savedUser.getPhoneNumber(), savedUser.getEmail(), savedUser.getCreatedAt());
    }
}
