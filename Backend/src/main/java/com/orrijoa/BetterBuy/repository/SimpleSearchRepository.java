package com.orrijoa.BetterBuy.repository;

import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.orrijoa.BetterBuy.models.Item;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
* This repository find items in mongoDB with given condition
* */
@Repository
public class SimpleSearchRepository implements SearchRepository {
    private final MongoTemplate mongoTemplate;
    private final MongoConverter converter;
    
    public SimpleSearchRepository(MongoTemplate mongoTemplate, MongoConverter converter) {
        this.mongoTemplate = mongoTemplate;
        this.converter = converter;
    }

    @Override
    public List<Item> findByText(String text) {
        // Use the DB configured from spring.data.mongodb.uri (no need for dbName)
        MongoCollection<Document> collection = mongoTemplate.getDb().getCollection("items");

        var pipeline = Arrays.asList(
            new Document("$search", new Document("text",
                new Document("query", text)
                    .append("path", Arrays.asList("name", "brand", "store", "category"))
            )),
            new Document("$sort", new Document("pricePerBaseAmount", 1))
        );

        List<Item> items = new ArrayList<>();
        for (Document doc : collection.aggregate(pipeline)) {
            items.add(converter.read(Item.class, doc));
        }
        return items;
    }
}
