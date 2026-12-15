package com.orrijoa.BetterBuy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.orrijoa.BetterBuy.models.Categories;
import com.orrijoa.BetterBuy.models.UnitList;
import com.orrijoa.BetterBuy.models.UnitToBaseMap;

@SpringBootApplication
public class BetterBuyApplication {

	// Cache Categories which stays same once created
	@Bean
	public Categories getCategories() {
		return new Categories();
	}

	// Cache Unitlist which stays same once created
	@Bean
	public UnitList getUnitTypeToUnit() {
		return new UnitList();
	}

	// Cache UnitToBaseMap which stays same once created
	@Bean
	public UnitToBaseMap getUnitToBaseMap() {
		return new UnitToBaseMap();
	}

	public static void main(String[] args) {
		SpringApplication.run(BetterBuyApplication.class, args);
	}

}
