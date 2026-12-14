package raystech.com.osusu_backend.dtos;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CreateOsusuCycleRequestTests {
    @Test
    void acceptsDistinctPositiveMembershipIds() {
        var request = request(List.of(4L, 2L, 9L));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(request).isEmpty());
        }
    }

    @Test
    void rejectsDuplicateMembershipIds() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var errors = factory.getValidator().validate(request(List.of(4L, 4L)));
            assertTrue(errors.stream().anyMatch(error -> error.getPropertyPath().toString()
                    .equals("payoutOrderUnique")));
        }
    }

    @Test
    void rejectsPastDateAndNonPositiveMembershipIds() {
        var request = request(List.of(0L, 2L));
        request.setStartDate(LocalDate.now().minusDays(1));
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var errors = factory.getValidator().validate(request);
            assertTrue(errors.stream().anyMatch(error -> error.getPropertyPath().toString().equals("startDate")));
            assertTrue(errors.stream().anyMatch(error -> error.getPropertyPath().toString()
                    .startsWith("memberIdsInPayoutOrder")));
        }
    }

    private CreateOsusuCycleRequest request(List<Long> members) {
        var request = new CreateOsusuCycleRequest();
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setMemberIdsInPayoutOrder(members);
        return request;
    }
}
