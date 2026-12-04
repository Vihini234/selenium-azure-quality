package com.vihini.inventory.product;

import com.vihini.inventory.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests: real controllers, templates and security rules, but the database
 * is replaced by a Mockito mock. Fast (no browser, no Azure SQL), so they run on
 * every build. The real SQL is covered by the Selenium + JDBC tests.
 */
@WebMvcTest
@Import(SecurityConfig.class)
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProductRepository products;

    @Test
    void anonymousUserIsSentToLogin() throws Exception {
        mvc.perform(get("/products"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginPageIsPublic() throws Exception {
        mvc.perform(get("/login"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("id=\"login-button\"")));
    }

    @Test
    @WithMockUser
    void searchShowsMatchingProducts() throws Exception {
        when(products.search("milk")).thenReturn(List.of(
                new Product(1, "MILK-1L", "Fresh milk 1L", 40, new BigDecimal("1.25"))));

        mvc.perform(get("/products").param("q", "milk"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("data-sku=\"MILK-1L\"")))
           .andExpect(content().string(containsString("1.25")));
    }

    @Test
    @WithMockUser(username = "qa-user")
    void validProductIsCreatedByTheLoggedInUser() throws Exception {
        mvc.perform(post("/products").with(csrf())
                .param("sku", "rice-5kg")           // lower case on purpose: stored upper case
                .param("name", "Rice 5kg")
                .param("quantity", "10")
                .param("unitPrice", "7.50"))
           .andExpect(redirectedUrl("/products"))
           .andExpect(flash().attribute("flash", "Product RICE-5KG created"));

        verify(products).create(any(ProductForm.class), eq("qa-user"));
    }

    @Test
    @WithMockUser
    void negativeQuantityIsRejectedAndNothingIsSaved() throws Exception {
        mvc.perform(post("/products").with(csrf())
                .param("sku", "BAD-QTY")
                .param("name", "Bad quantity")
                .param("quantity", "-1")
                .param("unitPrice", "1.00"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("Quantity cannot be negative")));

        verify(products, never()).create(any(), anyString());
    }

    @Test
    @WithMockUser
    void duplicateSkuIsRejected() throws Exception {
        when(products.skuExists("DUP-1")).thenReturn(true);

        mvc.perform(post("/products").with(csrf())
                .param("sku", "DUP-1")
                .param("name", "Duplicate")
                .param("quantity", "1")
                .param("unitPrice", "1.00"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("A product with this SKU already exists")));

        verify(products, never()).create(any(), anyString());
    }

    @Test
    @WithMockUser
    void postWithoutCsrfTokenIsForbidden() throws Exception {
        mvc.perform(post("/products").param("sku", "X").param("name", "X")
                .param("quantity", "1").param("unitPrice", "1"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void editingAnUnknownProductReturns404() throws Exception {
        when(products.findById(999)).thenReturn(Optional.empty());

        mvc.perform(get("/products/999/edit"))
           .andExpect(status().isNotFound());
    }
}
