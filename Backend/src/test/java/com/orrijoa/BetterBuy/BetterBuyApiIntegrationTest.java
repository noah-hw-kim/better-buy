package com.orrijoa.BetterBuy;

import com.jayway.jsonpath.JsonPath;
import com.orrijoa.BetterBuy.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full API flow against a real MongoDB in Docker.
 * Atlas Search (GET /items/{text}) is not covered: plain MongoDB does not support $search.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class BetterBuyApiIntegrationTest {

    private static final String API = "/api/better-buy";

    @Container
    @ServiceConnection
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ItemRepository itemRepository;

    @BeforeEach
    void cleanDatabase() {
        itemRepository.deleteAll();
    }

    private ResultActions postItems(String json) throws Exception {
        return mvc.perform(post(API + "/items").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String item(String name, String unit, double price, double amount, String category) {
        return """
                {"name":"%s","unit":"%s","price":%s,"amount":%s,"brand":"b","store":"s","category":"%s"}
                """.formatted(name, unit, price, amount, category);
    }

    @Test
    void createItemsStoresComputedPricePerBaseUnit() throws Exception {
        postItems("[" + item("milk", "us liquid gallon", 4.00, 1, "Dairy") + "]")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].id").isNotEmpty())
                .andExpect(jsonPath("$[0].pricePerBaseUnit").value(0.031))
                .andExpect(jsonPath("$[0].baseUnit").value("us fluid ounces"));
    }

    @Test
    void comparisonPicksCheaperItemAcrossMixedUnits() throws Exception {
        // $4 / 1 gallon = 0.031 per fl oz; $2 / 2 liters = 0.030 per fl oz
        String body = postItems("[" + item("gallon milk", "us liquid gallon", 4.00, 1, "Dairy") + ","
                + item("liter milk", "liter", 2.00, 2, "Dairy") + "]")
                .andReturn().getResponse().getContentAsString();
        List<String> ids = JsonPath.read(body, "$[*].id");

        mvc.perform(get(API + "/item-comparison/" + String.join(",", ids)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bestValItem.name").value("liter milk"))
                .andExpect(jsonPath("$.comparedItemsList.length()").value(2));
    }

    @Test
    void comparisonWithUnknownIdReturns404() throws Exception {
        mvc.perform(get(API + "/item-comparison/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Item not found: does-not-exist"));
    }

    @Test
    void negativePriceReturns400AndSavesNothing() throws Exception {
        postItems("[" + item("milk", "liter", -1, 1, "Dairy") + "]")
                .andExpect(status().isBadRequest());

        assertThat(itemRepository.count()).isZero();
    }

    @Test
    void unknownUnitReturns400() throws Exception {
        postItems("[" + item("milk", "parsec", 1, 1, "Dairy") + "]")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Unknown unit: parsec"));
    }

    @Test
    void allItemsAreSortedByCategoryThenUnitPrice() throws Exception {
        postItems("[" + item("pricey milk", "liter", 5.00, 1, "Dairy") + ","
                + item("cheap milk", "liter", 1.00, 1, "Dairy") + ","
                + item("bread", "pound", 3.00, 1, "Bread and Bakery") + "]")
                .andExpect(status().isCreated());

        mvc.perform(get(API + "/all-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("bread"))
                .andExpect(jsonPath("$[1].name").value("cheap milk"))
                .andExpect(jsonPath("$[2].name").value("pricey milk"))
                .andExpect(jsonPath("$[2].pricePerBaseUnit").value(closeTo(0.148, 0.001)));
    }
}
