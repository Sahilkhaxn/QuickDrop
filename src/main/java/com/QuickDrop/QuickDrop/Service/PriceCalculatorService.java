package com.QuickDrop.QuickDrop.Service;


import org.springframework.stereotype.Service;

@Service
public class PriceCalculatorService {
    private static final double BASE_PRICE = 50.0;
    private static final double PRICE_PER_KM = 8.0;
    private static final double WEIGHT_SURCHARGE_PER_KG = 10.0;
    private static final double FREE_WEIGHT_LIMIT = 2.0; // kg
    public Double calculatePrice(Double distance, Double weight) {
        double price = BASE_PRICE + (distance * PRICE_PER_KM);
        if (weight > FREE_WEIGHT_LIMIT) {
            price += (weight - FREE_WEIGHT_LIMIT) * WEIGHT_SURCHARGE_PER_KG;
        }
        return Math.max(price, BASE_PRICE);
    }
}
