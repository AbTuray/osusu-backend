package raystech.com.osusu_backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import raystech.com.osusu_backend.exceptions.ApiExceptionHandler;
import raystech.com.osusu_backend.services.GroupMemberServiceInterface;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GroupMemberControllerTests {

    private final GroupMemberServiceInterface service = mock(GroupMemberServiceInterface.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new GroupMemberController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void defaultsToFirstPageOfTwentyMembers() throws Exception {
        when(service.getActiveMembers(5L, 0, 20)).thenReturn(Page.empty(PageRequest.of(0, 20)));
        mvc.perform(get("/api/groups/5/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
        verify(service).getActiveMembers(5L, 0, 20);
    }

    @Test
    void rejectsInvalidPaginationBeforeCallingService() throws Exception {
        mvc.perform(get("/api/groups/5/members").param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void rejectsNonPositiveGroupId() throws Exception {
        mvc.perform(get("/api/groups/0/members"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void preservesOwnerAccessDenial() throws Exception {
        when(service.getActiveMembers(5L, 0, 20))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        mvc.perform(get("/api/groups/5/members"))
                .andExpect(status().isNotFound());
    }
}
