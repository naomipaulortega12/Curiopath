package com.naomi.curiopath.api.model;

public class PriceRangeDto {
    private MoneyDto startPrice;
    private MoneyDto endPrice;

    public PriceRangeDto() {
    }

    public PriceRangeDto(MoneyDto startPrice, MoneyDto endPrice) {
        this.startPrice = startPrice;
        this.endPrice = endPrice;
    }

    public MoneyDto getStartPrice() {
        return startPrice;
    }

    public void setStartPrice(MoneyDto startPrice) {
        this.startPrice = startPrice;
    }

    public MoneyDto getEndPrice() {
        return endPrice;
    }

    public void setEndPrice(MoneyDto endPrice) {
        this.endPrice = endPrice;
    }
}
