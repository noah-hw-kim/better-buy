package com.orrijoa.BetterBuy.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * represents a single record in ItemRepository
 * */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "items")
public class Item implements Comparable<Item> {
    @Id
    private String id;
    @NotBlank
    private String unit;
    @Positive
    private double price;
    @Positive
    private double amount;
    @NotBlank
    private String name;
    private String brand;
    private String store;
    private String category;
    private double pricePerBaseUnit;  // computed by the server, e.g) 1 gallon :  128 fluid oz
    private String baseUnit;          // computed by the server

    @Override
    public int compareTo(Item other) {
        return Double.compare(pricePerBaseUnit, other.getPricePerBaseUnit());
    }
}
