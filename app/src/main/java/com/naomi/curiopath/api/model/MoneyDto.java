package com.naomi.curiopath.api.model;

public class MoneyDto {
    private String currencyCode;
    private String units;
    private Integer nanos;

    public MoneyDto() {
    }

    public MoneyDto(String currencyCode, String units, Integer nanos) {
        this.currencyCode = currencyCode;
        this.units = units;
        this.nanos = nanos;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getUnits() {
        return units;
    }

    public void setUnits(String units) {
        this.units = units;
    }

    public Integer getNanos() {
        return nanos;
    }

    public void setNanos(Integer nanos) {
        this.nanos = nanos;
    }

    public double toDoubleAmount() {
        double val = 0.0;
        if (units != null) {
            try {
                val = Double.parseDouble(units);
            } catch (NumberFormatException ignored) {
            }
        }
        if (nanos != null) {
            val += nanos / 1000000000.0;
        }
        return val;
    }
}
