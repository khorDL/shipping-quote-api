package com.shippingquote.quote;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests behaviour through the HTTP API only. */
@SpringBootTest
@AutoConfigureMockMvc
class QuoteApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void oneKilogramCostsTheBasePrice() throws Exception {
        requestZoneAQuote("1.0")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.chargeableWeightKg").value(1))
                .andExpect(jsonPath("$.priceBeforeDiscount").value(8.00))
                .andExpect(jsonPath("$.discount").value(0.00))
                .andExpect(jsonPath("$.finalPrice").value(8.00));
    }

    @Test
    void partOfAKilogramIsRoundedUp() throws Exception {
        requestZoneAQuote("1.01")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.chargeableWeightKg").value(2))
                .andExpect(jsonPath("$.finalPrice").value(10.00));
    }

    @Test
    void eachAdditionalKilogramAddsTheSameAmount() throws Exception {
        requestZoneAQuote("5")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.chargeableWeightKg").value(5))
                .andExpect(jsonPath("$.finalPrice").value(16.00));
    }

    @Test
    void zoneBCostsMoreThanZoneA() throws Exception {
        requestQuote("1.0", "B", false)
                .andExpect(jsonPath("$.priceBeforeDiscount").value(10.40))
                .andExpect(jsonPath("$.finalPrice").value(10.40));
    }

    @Test
    void zoneCCostsTheMost() throws Exception {
        requestQuote("1.0", "C", false)
                .andExpect(jsonPath("$.priceBeforeDiscount").value(12.80))
                .andExpect(jsonPath("$.finalPrice").value(12.80));
    }

    @Test
    void memberGetsTenPercentOff() throws Exception {
        requestQuote("1.0", "A", true)
                .andExpect(jsonPath("$.priceBeforeDiscount").value(8.00))
                .andExpect(jsonPath("$.discount").value(0.80))
                .andExpect(jsonPath("$.finalPrice").value(7.20));
    }

    @Test
    void zoneAndMemberDiscountWorkTogether() throws Exception {
        requestQuote("2.5", "B", true)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.chargeableWeightKg").value(3))
                .andExpect(jsonPath("$.priceBeforeDiscount").value(15.60))
                .andExpect(jsonPath("$.discount").value(1.56))
                .andExpect(jsonPath("$.finalPrice").value(14.04));
    }

    @Test
    void zeroWeightIsRejected() throws Exception {
        expectRejected(requestZoneAQuote("0"));
    }

    @Test
    void negativeWeightIsRejected() throws Exception {
        expectRejected(requestZoneAQuote("-1"));
    }

    @Test
    void exactlyThirtyKilogramsIsAccepted() throws Exception {
        requestZoneAQuote("30")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.finalPrice").value(66.00));
    }

    @Test
    void overThirtyKilogramsIsRejected() throws Exception {
        expectRejected(requestZoneAQuote("30.01"));
    }

    @Test
    void unknownZoneIsRejected() throws Exception {
        expectRejected(requestQuote("1.0", "Z", false));
    }

    @Test
    void missingWeightIsRejected() throws Exception {
        expectRejected(send("""
                {"zone": "A", "member": false}
                """));
    }

    @Test
    void missingZoneIsRejected() throws Exception {
        expectRejected(send("""
                {"weightKg": 1.0, "member": false}
                """));
    }

    @Test
    void missingMemberIsRejected() throws Exception {
        expectRejected(send("""
                {"weightKg": 1.0, "zone": "A"}
                """));
    }

    @Test
    void creatingAQuoteReturnsAnIdentifier() throws Exception {
        requestZoneAQuote("1.0")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void savedQuoteCanBeReadAgain() throws Exception {
        long id = createdId(requestQuote("2.5", "B", true));

        mvc.perform(get("/quotes/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.chargeableWeightKg").value(3))
                .andExpect(jsonPath("$.priceBeforeDiscount").value(15.60))
                .andExpect(jsonPath("$.discount").value(1.56))
                .andExpect(jsonPath("$.finalPrice").value(14.04));
    }

    @Test
    void unknownQuoteIsNotFound() throws Exception {
        mvc.perform(get("/quotes/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void repeatingARequestCreatesASeparateQuote() throws Exception {
        long first = createdId(requestZoneAQuote("1.0"));
        long second = createdId(requestZoneAQuote("1.0"));

        assertNotEquals(first, second);
    }

    private long createdId(ResultActions result) throws Exception {
        String body = result.andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private void expectRejected(ResultActions result) throws Exception {
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    private ResultActions requestZoneAQuote(String weightKg) throws Exception {
        return requestQuote(weightKg, "A", false);
    }

    private ResultActions requestQuote(String weightKg, String zone, boolean member) throws Exception {
        String body = """
                {"weightKg": %s, "zone": "%s", "member": %s}
                """.formatted(weightKg, zone, member);
        return send(body);
    }

    private ResultActions send(String body) throws Exception {
        return mvc.perform(post("/quotes").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
