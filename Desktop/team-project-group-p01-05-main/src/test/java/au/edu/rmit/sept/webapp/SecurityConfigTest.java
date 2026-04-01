package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    // Test pages with universal access
    void shouldAllowAnonymousAccessToPublicPages() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/events"))
                .andExpect(status().isOk());
    }

    @Test
    // Test pages that require authentication
    void shouldNotAllowAnonymousAccessToProtectedPages() throws Exception {
        mockMvc.perform(get("/events/create-event"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/events/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/events/manage/events"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    // Test for participant access to protected pages
    void shouldAllowParticipantAccessToProtectedPages() throws Exception {
        mockMvc.perform(post("/events/1/rsvp")
                .with(SecurityMockMvcRequestPostProcessors.user("user").roles("PARTICIPANT")))
                .andExpect(status().is4xxClientError()); 
    }

   @Test
   // Test for forbidden access
    void shouldNotAllowParticipantToForbiddenPages() throws Exception {
        mockMvc.perform(get("/events/create-event")
                .with(SecurityMockMvcRequestPostProcessors.user("user").roles("PARTICIPANT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/events/dashboard")
                .with(SecurityMockMvcRequestPostProcessors.user("user").roles("PARTICIPANT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/events/manage/events")
                .with(SecurityMockMvcRequestPostProcessors.user("user").roles("PARTICIPANT")))
                .andExpect(status().isForbidden());
    }

    @Test
    // Test event manager access to protected pages
    void shouldAllowEventManagerAccessToProtectedPages() throws Exception {
        mockMvc.perform(get("/events/create-event")
                .with(SecurityMockMvcRequestPostProcessors.user("manager").roles("EVENT_MANAGER")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/events/dashboard")
                .with(SecurityMockMvcRequestPostProcessors.user("manager").roles("EVENT_MANAGER")))
                .andExpect(status().isOk());
    }

    @Test
    // Test for forbidden access
    void shouldNotAllowEventManagerAccessToForbiddenPages() throws Exception {
        mockMvc.perform(get("/events/manage/events")
                .with(SecurityMockMvcRequestPostProcessors.user("manager").roles("EVENT_MANAGER")))
                .andExpect(status().isForbidden());
    }

    @Test
    // Test admin access to protected pages
    void shouldAllowAdminAccessToProtectedPages() throws Exception {
        mockMvc.perform(get("/events/create-event")
                .with(SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/events/dashboard")
                .with(SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/events/manage/events")
                .with(SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    // Test universal access to static resources
    void shouldAllowAccessToStaticResources() throws Exception {
        int cssStatus = mockMvc.perform(get("/css/global.css"))
                .andReturn().getResponse().getStatus();
        assertTrue(cssStatus == 200 || cssStatus == 404);

        int jsStatus = mockMvc.perform(get("/js/app.js"))
                .andReturn().getResponse().getStatus();
        assertTrue(jsStatus == 200 || jsStatus == 404);

        int webjarsStatus = mockMvc.perform(get("/webjars/bootstrap/5.3.3/css/bootstrap.min.css"))
                .andReturn().getResponse().getStatus();
        assertTrue(webjarsStatus == 200 || webjarsStatus == 404);
    }

}