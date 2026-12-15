package com.orrijoa.BetterBuy.service;

import com.orrijoa.BetterBuy.models.*;
import com.orrijoa.BetterBuy.repository.ItemRepository;
import com.orrijoa.BetterBuy.repository.SearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class BetterBuyService {
    @Autowired
    private ItemRepository itemRepo;
    @Autowired
    private SearchRepository searchRepo;
    @Autowired
    private UnitList unitList;
    @Autowired
    private Categories categories;
    @Autowired
    private UnitToBaseMap unitToBaseMap;
    private final double DECIMAL_PLACE = 1000.0;

    /*
    * Used for frontend set up ---------------------------------------------------
    * */

    public UnitList getUnitList() {
        return unitList;
    }

    public Categories getCategories() {
        return categories;
    }

    // return all records from ItemRepository
    public List<Item> getAllItems() {
        return itemRepo.findAll(Sort.by(Sort.Direction.ASC, "category").and(Sort.by(Sort.Direction.ASC, "pricePerBaseUnit")));
    }


    /*
     * Methods for item CRUD operations ---------------------------------------------------
     * */

    // save new items to ItemRepository
    public List<Item> createItems(List<Item> items) {
        List<Item> itemList = new ArrayList<>();

        for (Item i : items) {
            if (unitToBaseMap.getBaseAmount(i.getUnit()) == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown unit: " + i.getUnit());
            }
            Item saveItem = Item.builder()
                    .unit(i.getUnit())
                    .price(i.getPrice())
                    .amount(i.getAmount())
                    .name(i.getName())
                    .brand(i.getBrand())
                    .store(i.getStore())
                    .category(i.getCategory())
                    .pricePerBaseUnit(calculatePricePerBaseAmount(i))
                    .baseUnit(defineBaseUnit(i))
                    .build();
            itemList.add(saveItem);
        }
        return itemRepo.saveAll(itemList);
    }

    // helper method used in createItems()
    private double calculatePricePerBaseAmount(Item item) {
        // amount that converted to the base unit
        double result = -1;
        double baseAmount = unitToBaseMap.getBaseAmount(item.getUnit()) * item.getAmount();
        if (baseAmount != 0) {
            result = item.getPrice() / baseAmount;
        }
        result = Math.round(result * DECIMAL_PLACE);
        result = result / DECIMAL_PLACE;

        return result;
    }

    // helper method used in createItems()
    private String defineBaseUnit(Item item) {
        String itemUnit = item.getUnit();
        Map<String, Set<String>> baseUnitToUnits = unitToBaseMap.getBaseUnitToUnits();

        for (String baseUnit : baseUnitToUnits.keySet()) {
            if (baseUnitToUnits.get(baseUnit).contains(itemUnit)) {
                return baseUnit;
            }
        }
        return null;
    }
    // creates a comparison obj using itemIds
    public Comparison getBestValue(String[] itemIdList) {
        List<Item> itemList = new ArrayList<>();
        for (String itemId : itemIdList) {
            itemList.add(itemRepo.findById(itemId).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found: " + itemId)));
        }
        return new Comparison(itemList);
    }

    // return search records from SearchRepository
    public List<Item> getSearchedItems(String text) {
        return searchRepo.findByText(text);
    }

    // remove an item from the ItemRepository by itemId
    public void deleteItem(String itemId) {
        itemRepo.deleteById(itemId);
    }

    // remove all items from the ItemRepository
    public void deleteAllItems() {
        itemRepo.deleteAll();
    }
}
