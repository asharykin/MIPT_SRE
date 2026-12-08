package com.mipt.sre.greeting.api;

import com.mipt.sre.greeting.config.RuntimeIdentity;
import com.mipt.sre.greeting.service.GreetingFeature;
import com.mipt.sre.greeting.service.ReadinessState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        GreetingController.class,
        FeatureAdminController.class,
        HealthController.class
})
@Import({GreetingFeature.class, ReadinessState.class})
class GreetingApiTest {
    @Autowired
    private MockMvc mvc;

    @MockBean
    private RuntimeIdentity identity;

    @BeforeEach
    void setUp() {
        when(identity.podName()).thenReturn("test-pod");
    }

    @Test
    void rootEndpointKeepsLegacyGreeting() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("hello"))
                .andExpect(jsonPath("$.pod").value("test-pod"));
    }

    @Test
    void featureStartsDisabled() throws Exception {
        mvc.perform(get("/message"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("hello"))
                .andExpect(jsonPath("$.newGreeting").value(false));

        mvc.perform(get("/admin/feature"))
                .andExpect(jsonPath("$.enabled").value(false));
    }

    @Test
    void enablingFeatureChangesMessageImmediately() throws Exception {
        mvc.perform(get("/admin/feature").param("enabled", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true));

        mvc.perform(get("/message"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello! New greeting"))
                .andExpect(jsonPath("$.newGreeting").value(true));
    }

    @Test
    void disablingFeatureRestoresOriginalMessage() throws Exception {
        mvc.perform(get("/admin/feature").param("enabled", "true"));
        mvc.perform(get("/admin/feature").param("enabled", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));

        mvc.perform(get("/message"))
                .andExpect(jsonPath("$.message").value("hello"));
    }

    @Test
    void readingFeatureStatusDoesNotChangeIt() throws Exception {
        mvc.perform(get("/admin/feature").param("enabled", "true"));
        mvc.perform(get("/admin/feature"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true));
    }

    @Test
    void invalidFeatureValueReturnsBadRequestAndDoesNotChangeState() throws Exception {
        mvc.perform(get("/admin/feature").param("enabled", "true"));
        mvc.perform(get("/admin/feature").param("enabled", "maybe"))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/message"))
                .andExpect(jsonPath("$.newGreeting").value(true))
                .andExpect(jsonPath("$.message").value("Hello! New greeting"));
    }

    @Test
    void livenessAlwaysReturnsAlive() throws Exception {
        mvc.perform(get("/live"))
                .andExpect(status().isOk())
                .andExpect(content().string("alive"));
    }

    @Test
    void readinessCanBeDisabledAndRestored() throws Exception {
        mvc.perform(post("/unready"))
                .andExpect(status().isOk())
                .andExpect(content().string("flag=false"));

        mvc.perform(get("/ready"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string("not ready"));

        mvc.perform(post("/ready-on"))
                .andExpect(status().isOk())
                .andExpect(content().string("flag=true"));

        mvc.perform(get("/ready"))
                .andExpect(status().isOk())
                .andExpect(content().string("ready"));
    }
}
