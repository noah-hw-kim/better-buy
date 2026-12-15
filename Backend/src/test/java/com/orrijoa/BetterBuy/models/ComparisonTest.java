package com.orrijoa.BetterBuy.models;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ComparisonTest {

    private static Item item(String name, double pricePerBaseUnit) {
        return Item.builder().name(name).pricePerBaseUnit(pricePerBaseUnit).build();
    }

    @Test
    void picksLowestPricePerBaseUnit() {
        Item cheap = item("cheap", 0.031);
        Comparison comparison = new Comparison(List.of(item("a", 0.05), cheap, item("b", 0.04)));

        assertThat(comparison.getBestValItem()).isEqualTo(cheap);
        assertThat(comparison.getComparedItemsList()).hasSize(3);
    }

    @Test
    void firstItemWinsATie() {
        Item first = item("first", 0.02);
        Comparison comparison = new Comparison(List.of(first, item("second", 0.02)));

        assertThat(comparison.getBestValItem()).isSameAs(first);
    }

    @Test
    void singleItemIsTheBestValue() {
        Item only = item("only", 1.0);

        assertThat(new Comparison(List.of(only)).getBestValItem()).isSameAs(only);
    }
}
