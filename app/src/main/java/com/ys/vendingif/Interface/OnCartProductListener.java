package com.ys.vendingif.Interface;


import com.ys.vendingif.DbModel.Products;

public interface OnCartProductListener {
    void onProductUpdate(Products productsList);
}
