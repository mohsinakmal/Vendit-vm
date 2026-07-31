package com.ys.vendingif.Interface;


import com.ys.vendingif.DbModel.Products;

public interface OnProductSelectedListener {
    void onQuantity(Products products);
    default void onItemRemove(Products productsList, int pos){

    }
}
