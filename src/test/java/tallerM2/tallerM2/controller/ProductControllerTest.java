package tallerM2.tallerM2.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.services.IProductService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests unitarios de ProductController.
 * Criterios de aceptación CA3.1 (DTOs), CA3.2 (validación), CA3.3 (paginación), CA3.4 (error handling).
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IProductService productService;

    private ProductResponse sampleResponse() {
        return new ProductResponse(1L, "Samsung Galaxy", 100, 10, "Taller 2M", Collections.emptyList());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /all/{taller} devuelve una página de productos")
    void getAllPaginated() throws Exception {
        when(productService.findAll(anyString(), any()))
                .thenReturn(new PageImpl<>(Arrays.asList(sampleResponse()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/v1/product/all/Taller 2M")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(productService).findAll(anyString(), any());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /all/product/cant/{taller} devuelve productos con cant > 0")
    void getAllCantGreaterThanZero() throws Exception {
        when(productService.findAllCantThanCero(anyString(), any()))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        mockMvc.perform(get("/api/v1/product/all/product/cant/Taller 2M")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(productService).findAllCantThanCero(anyString(), any());
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    @DisplayName("POST /save crea un producto y devuelve 201")
    void saveProduct() throws Exception {
        when(productService.save(any(), any()))
                .thenReturn(sampleResponse());

        mockMvc.perform(multipart("/api/v1/product/save")
                        .file(new MockMultipartFile("files", "foto.png", "image/png", new byte[]{1, 2, 3}))
                        .param("name", "Samsung Galaxy")
                        .param("price", "100")
                        .param("cant", "10")
                        .param("taller", "Taller 2M"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Samsung Galaxy"))
                .andExpect(jsonPath("$.price").value(100));

        verify(productService).save(any(), any(ProductCreateRequest.class));
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    @DisplayName("DELETE /delete/{id} devuelve 200 y elimina")
    void deleteProduct() throws Exception {
        when(productService.deleteById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(delete("/api/v1/product/delete/1"))
                .andExpect(status().isOk());

        verify(productService).deleteById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /image/{name} con nombre inválido devuelve 400")
    void getImageWithInvalidName() throws Exception {
        mockMvc.perform(get("/api/v1/product/image/../../etc/passwd"))
                .andExpect(status().isBadRequest());
    }
}