package raystech.com.osusu_backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AcceptInvitationRequest {
    @NotBlank(message = "Invitation code is required")
    @Pattern(regexp = "^[A-Za-z0-9_-]{43}$", message = "Invalid invitation code format")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String code;
}
