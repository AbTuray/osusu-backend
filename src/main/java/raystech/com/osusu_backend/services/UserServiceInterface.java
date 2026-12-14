package raystech.com.osusu_backend.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import raystech.com.osusu_backend.dtos.RegisterRequest;
import raystech.com.osusu_backend.dtos.UserResponse;

public interface UserServiceInterface {

    UserResponse register(@NotNull @Valid RegisterRequest request);

}
