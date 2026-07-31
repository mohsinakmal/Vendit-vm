package com.ys.vendingif.ViewModel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ys.vendingif.DbModel.Products;

import java.util.ArrayList;
import java.util.List;

public class CartViewModel extends ViewModel {

    private final MutableLiveData<List<Products>> productsLiveData = new MutableLiveData<>();

    public LiveData<List<Products>> getProducts() {
        return productsLiveData;
    }

    public void loadProducts(Products product) {
        List<Products> currentList = productsLiveData.getValue();
        if (currentList != null) {
            currentList.add(product);
            productsLiveData.setValue(currentList);
        }
    }
    public void clearItems() {
        productsLiveData.setValue(new ArrayList<>());
    }
}
