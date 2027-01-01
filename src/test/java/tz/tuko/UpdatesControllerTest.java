package tz.tuko;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Optional;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UpdatesController.class)
class UpdatesControllerTest {
    @Autowired MockMvc mvc;
    @MockBean UpdateRepository repository;

    @Test void listsUpdatesInRequestedLanguage() throws Exception {
        UpdateArticle article = article();
        when(repository.findAllByPublishedTrueOrderBySlugAsc()).thenReturn(java.util.List.of(article));
        mvc.perform(get("/api/updates?lang=en")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Wakala update"));
    }

    @Test void getsLocalizedArticleBody() throws Exception {
        UpdateArticle article = article();
        when(repository.findById("wakala-update")).thenReturn(Optional.of(article));
        mvc.perform(get("/api/updates/wakala-update?lang=sw")).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Taarifa ya Wakala"))
                .andExpect(jsonPath("$.body").value("Maudhui yanakuja hivi karibuni"));
    }

    @Test void returnsJson404ForUnknownSlug() throws Exception {
        when(repository.findById("missing")).thenReturn(Optional.empty());
        mvc.perform(get("/api/updates/missing")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("not_found"));
    }

    private UpdateArticle article() {
        return new UpdateArticle("wakala-update", "Wakala update", "Taarifa ya Wakala", "Excerpt", "Dondoo",
                "Content coming soon", "Maudhui yanakuja hivi karibuni");
    }
}
