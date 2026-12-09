package vn.iotstar;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SpringBootGraphqlApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void thymeleafPagesLoadCleanly() throws Exception {
        mockMvc.perform(get("/home")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/products")).andExpect(status().isOk());
    }

    @Test
    void graphQLHomeQueriesSortedByPriceAscAndByCategoryWork() throws Exception {
        // 1. Products sorted by price ASC
        String sortQuery = """
                { "query": "query { productsSortedByPriceAsc { id title price category { id name } } }" }
                """;
        MvcResult sortRes = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sortQuery))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.productsSortedByPriceAsc").isArray())
                .andReturn();

        JsonNode list = objectMapper.readTree(sortRes.getResponse().getContentAsString())
                .path("data").path("productsSortedByPriceAsc");
        assertThat(list.size()).isGreaterThanOrEqualTo(5);
        for (int i = 1; i < list.size(); i++) {
            assertThat(list.get(i).path("price").asDouble())
                    .isGreaterThanOrEqualTo(list.get(i - 1).path("price").asDouble());
        }

        // 2. Products by 01 Category
        String firstCatId = list.get(0).path("category").path("id").asText();
        String byCatBody = objectMapper.writeValueAsString(Map.of(
                "query", "query($catId: ID!) { productsByCategory(categoryId: $catId) { id title price category { id name } } }",
                "variables", Map.of("catId", firstCatId)
        ));
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(byCatBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.productsByCategory[0].category.id").value(firstCatId));
    }

    @Test
    void graphQLCrudSearchAndPaginationForCategoryAndProductWork() throws Exception {
        // 1. Create Category
        String createCateBody = objectMapper.writeValueAsString(Map.of(
                "query", "mutation($input: CategoryInput!) { createCategory(input: $input) { id name status } }",
                "variables", Map.of("input", Map.of("name", "GraphQL Test Category", "images", "/images/camera.jpg", "status", 1))
        ));
        MvcResult cateRes = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createCategory.name").value("GraphQL Test Category"))
                .andReturn();
        String cateId = objectMapper.readTree(cateRes.getResponse().getContentAsString())
                .path("data").path("createCategory").path("id").asText();

        // 2. Paginated Search Category
        String searchCateBody = objectMapper.writeValueAsString(Map.of(
                "query", "query($kw: String) { categoriesPaginated(keyword: $kw, page: 0, size: 5) { totalElements content { id name } } }",
                "variables", Map.of("kw", "GraphQL Test")
        ));
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchCateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoriesPaginated.totalElements").value(1));

        // 3. Create Product
        String createProdBody = objectMapper.writeValueAsString(Map.of(
                "query", "mutation($input: ProductInput!) { createProduct(input: $input) { id title price } }",
                "variables", Map.of("input", Map.of(
                        "title", "GraphQL Camera Test",
                        "quantity", 5,
                        "price", 12500000.0,
                        "description", "Test camera",
                        "images", "/images/camera.jpg",
                        "categoryId", cateId
                ))
        ));
        MvcResult prodRes = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProdBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createProduct.title").value("GraphQL Camera Test"))
                .andReturn();
        String prodId = objectMapper.readTree(prodRes.getResponse().getContentAsString())
                .path("data").path("createProduct").path("id").asText();

        // 4. Paginated Search Product
        String searchProdBody = objectMapper.writeValueAsString(Map.of(
                "query", "query($kw: String) { productsPaginated(keyword: $kw, page: 0, size: 5) { totalElements content { id title } } }",
                "variables", Map.of("kw", "Camera Test")
        ));
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchProdBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productsPaginated.totalElements").value(1));

        // 5. Delete Product & Category
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "query", "mutation($id: ID!) { deleteProduct(id: $id) }",
                                "variables", Map.of("id", prodId)
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleteProduct").value(true));

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "query", "mutation($id: ID!) { deleteCategory(id: $id) }",
                                "variables", Map.of("id", cateId)
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleteCategory").value(true));
    }
}
