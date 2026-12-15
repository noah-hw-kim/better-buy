package com.orrijoa.BetterBuy.models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class UnitToBaseMapTest {

    private final UnitToBaseMap map = new UnitToBaseMap();

    @ParameterizedTest(name = "1 {0} = {1} base units")
    @CsvSource({
            "us liquid gallon, 128.0",
            "liter,            33.814",
            "us fluid ounces,  1.0",
            "pound,            16.0",
            "kilogram,         35.274",
            "mass ounces,      1.0",
            "foot,             12.0",
            "meter,            39.370",
            "inch,             1.0"
    })
    void convertsOneUnitToBaseAmount(String unit, double expected) {
        assertThat(map.getBaseAmount(unit)).isCloseTo(expected, within(0.001));
    }

    @Test
    void unknownUnitHasNoBaseAmount() {
        assertThat(map.getBaseAmount("parsec")).isNull();
    }

    @Test
    void everyListedUnitHasAConversion() {
        new UnitList().getUnitTypeToUnit().values().stream()
                .flatMap(Set::stream)
                .forEach(unit -> assertThat(map.getBaseAmount(unit)).as(unit).isNotNull());
    }
}
