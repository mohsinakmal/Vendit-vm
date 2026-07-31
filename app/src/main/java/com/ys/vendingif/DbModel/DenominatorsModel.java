package com.ys.vendingif.DbModel;

public class DenominatorsModel {
    int amount = 0;

    public DenominatorsModel(int amount) {
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
