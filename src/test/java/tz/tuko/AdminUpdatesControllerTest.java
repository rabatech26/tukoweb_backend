package tz.tuko;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = AdminUpdatesController.class, properties = "app.admin.api-key=test-key")
class AdminUpdatesControllerTest {
    @Autowired MockMvc mvc;
    @MockBean UpdateRepository updates;
    @MockBean ProductRepository products;

    @Test void requiresAdminKey() throws Exception {
        mvc.perform(get("/api/admin/updates"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("unauthorized"));
        verifyNoInteractions(updates);
    }

    @Test void createsBilingualUpdateLinkedToProduct() throws Exception {
        when(updates.existsById("wakala-launch-note")).thenReturn(false);
        when(products.existsById("wakala-guard")).thenReturn(true);
        when(updates.save(any(UpdateArticle.class))).thenAnswer(invocation -> invocation.getArgument(0));
        String json = """
                {"titleEn":"Wakala launch note","titleSw":"Taarifa ya uzinduzi wa Wakala",
                 "excerptEn":"A short summary","excerptSw":"Muhtasari mfupi",
                 "bodyEn":"Full update body","bodySw":"Maudhui kamili",
                 "productSlug":"wakala-guard","published":true}
                """;
        mvc.perform(post("/api/admin/updates").header("X-Admin-Key", "test-key")
                        .contentType("application/json").content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("wakala-launch-note"))
                .andExpect(jsonPath("$.productSlug").value("wakala-guard"))
                .andExpect(jsonPath("$.published").value(true));
    }
}
