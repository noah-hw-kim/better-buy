package com.orrijoa.BetterBuy.service;

import com.orrijoa.BetterBuy.models.Item;
import com.orrijoa.BetterBuy.models.UnitToBaseMap;
import com.orrijoa.BetterBuy.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BetterBuyServiceTest {

    @Mock
    private ItemRepository itemRepo;

    @Spy
    private UnitToBaseMap unitToBaseMap = new UnitToBaseMap();

    @InjectMocks
    private BetterBuyService service;

    private static Item input(String unit, double price, double amount) {
        return Item.builder().name("milk").unit(unit).price(price).amount(amount).build();
    }

    @Test
    void createItemsComputesPricePerBaseUnit() {
        when(itemRepo.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        List<Item> saved = service.createItems(List.of(
                input("us liquid gallon", 4.00, 1),   // $4 / 128 fl oz
                input("pound", 8.00, 2)));            // $8 / 32 oz

        assertThat(saved.get(0).getPricePerBaseUnit()).isEqualTo(0.031);
        assertThat(saved.get(0).getBaseUnit()).isEqualTo("us fluid ounces");
        assertThat(saved.get(1).getPricePerBaseUnit()).isEqualTo(0.25);
        assertThat(saved.get(1).getBaseUnit()).isEqualTo("mass ounces");
    }

    @Test
    void createItemsRejectsUnknownUnit() {
        assertThatThrownBy(() -> service.createItems(List.of(input("parsec", 1, 1))))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(itemRepo, never()).saveAll(anyList());
    }

    @Test
    void getBestValueReturns404ForMissingItem() {
        when(itemRepo.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getBestValue(new String[]{"missing"}))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void getBestValueComparesStoredItems() {
        Item cheap = Item.builder().id("1").pricePerBaseUnit(0.02).build();
        Item pricey = Item.builder().id("2").pricePerBaseUnit(0.05).build();
        when(itemRepo.findById("1")).thenReturn(Optional.of(cheap));
        when(itemRepo.findById("2")).thenReturn(Optional.of(pricey));

        assertThat(service.getBestValue(new String[]{"2", "1"}).getBestValItem()).isEqualTo(cheap);
    }
}
