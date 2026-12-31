package tz.tuko;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = ProductsController.class, properties = "app.admin.api-key=test-secret")
class ProductsControllerTest {
    @Autowired MockMvc mvc;
    @MockBean ProductRepository repository;

    @Test void listsPublishedProductInSwahili() throws Exception {
        when(repository.findAllByPublishedTrueOrderByNameEnAsc()).thenReturn(List.of(product()));
        mvc.perform(get("/api/products?lang=sw")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Bidhaa"))
                .andExpect(jsonPath("$[0].description").value("Maelezo"));
    }

    @Test void requiresAdminKeyToCreateProduct() throws Exception {
        mvc.perform(post("/api/admin/products").contentType("application/json").content(body()))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error.code").value("unauthorized"));
        verify(repository, never()).save(any());
    }

    @Test void createsProductWithAdminKey() throws Exception {
        when(repository.existsById("new-device")).thenReturn(false);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        mvc.perform(post("/api/admin/products").header("X-Admin-Key", "test-secret")
                        .contentType("application/json").content(body()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.slug").value("new-device"))
                .andExpect(jsonPath("$.name").value("New Device"));
    }

    @Test void rejectsDuplicateProductSlug() throws Exception {
        when(repository.existsById("new-device")).thenReturn(true);
        mvc.perform(post("/api/admin/products").header("X-Admin-Key", "test-secret")
                        .contentType("application/json").content(body()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.error.code").value("product_exists"));
    }

    @Test void validatesProductFields() throws Exception {
        mvc.perform(post("/api/admin/products").header("X-Admin-Key", "test-secret")
                        .contentType("application/json").content("{\"nameEn\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error.code").value("invalid_request"));
    }

    @Test void adminCanListProductsIncludingHiddenOnes() throws Exception {
        when(repository.findAllByOrderByNameEnAsc()).thenReturn(List.of(new ProductEntry("product", "Product", "Bidhaa", "Description", "Maelezo", null, false)));
        mvc.perform(get("/api/admin/products").header("X-Admin-Key", "test-secret"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].published").value(false))
                .andExpect(jsonPath("$[0].nameSw").value("Bidhaa"));
    }

    @Test void updatesProductAndCanRemoveItsImage() throws Exception {
        ProductEntry existing = new ProductEntry("product", "Product", "Bidhaa", "Description", "Maelezo", "/images/old.webp", true);
        when(repository.findById("product")).thenReturn(java.util.Optional.of(existing));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        mvc.perform(put("/api/admin/products/product").header("X-Admin-Key", "test-secret")
                        .contentType("application/json").content(bodyWithoutImage()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.imagePath").doesNotExist());
    }

    @Test void deletesProduct() throws Exception {
        when(repository.existsById("product")).thenReturn(true);
        mvc.perform(delete("/api/admin/products/product").header("X-Admin-Key", "test-secret"))
                .andExpect(status().isNoContent());
        verify(repository).deleteById("product");
    }

    private ProductEntry product() { return new ProductEntry("product", "Product", "Bidhaa", "Description", "Maelezo", null, true); }
    private String body() { return "{\"nameEn\":\"New Device\",\"nameSw\":\"Kifaa Kipya\",\"descriptionEn\":\"English details\",\"descriptionSw\":\"Maelezo\",\"imagePath\":\"/images/device.webp\",\"published\":true}"; }
    private String bodyWithoutImage() { return "{\"nameEn\":\"Product\",\"nameSw\":\"Bidhaa\",\"descriptionEn\":\"Updated\",\"descriptionSw\":\"Yamesasishwa\",\"imagePath\":\"\",\"published\":true}"; }
}
