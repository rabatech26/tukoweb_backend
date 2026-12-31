package tz.tuko;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WaitlistController.class)
class WaitlistControllerTest {
    @Autowired MockMvc mvc;
    @MockBean WaitlistRepository repository;
    @MockBean WaitlistRateLimiter limiter;

    @Test void acceptsAndNormalizesSignup() throws Exception {
        when(limiter.allow(any())).thenReturn(true);
        when(repository.existsByEmailOrPhone("hello@example.com", "+255712345678")).thenReturn(false);
        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"  Asha  \",\"email\":\"HELLO@Example.com\",\"phone\":\"+255 712 345 678\",\"consent\":true}"))
                .andExpect(status().isAccepted());
        verify(repository).save(argThat(entry -> entry.getEmail().equals("hello@example.com")));
    }

    @Test void rejectsInvalidInputWithConsistentJson() throws Exception {
        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"bad\",\"phone\":\"x\",\"consent\":false}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error.code").value("invalid_request"));
        verifyNoInteractions(repository);
    }

    @Test void ignoresDuplicateEmail() throws Exception {
        when(limiter.allow(any())).thenReturn(true);
        when(repository.existsByEmailOrPhone("hello@example.com", "+255712345678")).thenReturn(true);
        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Asha\",\"email\":\"hello@example.com\",\"phone\":\"+255712345678\",\"consent\":true}"))
                .andExpect(status().isAccepted());
        verify(repository, never()).save(any());
    }

    @Test void ignoresDuplicatePhoneAcrossTanzaniaPhoneFormats() throws Exception {
        when(limiter.allow(any())).thenReturn(true);
        when(repository.existsByEmailOrPhone("new@example.com", "+255712345678")).thenReturn(true);
        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Asha\",\"email\":\"new@example.com\",\"phone\":\"0712 345 678\",\"consent\":true}"))
                .andExpect(status().isAccepted());
        verify(repository, never()).save(any());
    }

    @Test void rejectsPhoneWithoutEnoughDigitsAfterNormalization() throws Exception {
        when(limiter.allow(any())).thenReturn(true);
        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Asha\",\"email\":\"hello@example.com\",\"phone\":\"+++++++++\",\"consent\":true}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error.code").value("invalid_request"));
        verifyNoInteractions(repository);
    }

    @Test void rateLimitsRequests() throws Exception {
        when(limiter.allow(any())).thenReturn(false);
        mvc.perform(post("/api/waitlist").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Asha\",\"email\":\"hello@example.com\",\"phone\":\"+255712345678\",\"consent\":true}"))
                .andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.error.code").value("rate_limited"));
    }
}
