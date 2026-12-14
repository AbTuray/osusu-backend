package raystech.com.osusu_backend.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.repositories.UserRepository;
import raystech.com.osusu_backend.dtos.RegisterRequest;
import raystech.com.osusu_backend.dtos.UserResponse;
import raystech.com.osusu_backend.services.UserServiceInterface;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserServiceInterface userService;
    private final UserRepository userRepository;

    public AuthController(UserServiceInterface userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken csrfToken) {
        return new CsrfResponse(csrfToken.getHeaderName(), csrfToken.getToken());
    }

    @GetMapping("/me")
    public UserResponse currentUser(Authentication authentication) {
        var user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return new UserResponse(user.getId(), user.getFullName(), user.getPhoneNumber(),
                user.getEmail(), user.getCreatedAt());
    }

    public record CsrfResponse(String headerName, String token) {
    }
}
