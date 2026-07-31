package com.ys.vendingif.DbModel;

import java.util.List;

public class CategoryModel {

    String title;
    String catId;
    List<Products> productsList;
    List<CategoryModel> subCategory;
    Products product;

    public CategoryModel() {
    }

    public CategoryModel(String title, List<Products> productsList) {
        this.title = title;
        this.productsList = productsList;
    }

    public CategoryModel(String title, String catId, Products product) {
        this.title = title;
        this.catId = catId;
        this.product = product;
    }


    public CategoryModel(List<CategoryModel> subCategory, String title) {
        this.title = title;
        this.productsList = productsList;
        this.subCategory = subCategory;
    }

    public CategoryModel(String catId, String title) {
        this.catId = catId;
        this.title = title;
    }

    public String getCatId() {
        return catId;
    }

    public void setCatId(String catId) {
        this.catId = catId;
    }

    public List<CategoryModel> getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(List<CategoryModel> subCategory) {
        this.subCategory = subCategory;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Products> getProductsList() {
        return productsList;
    }

    public void setProductsList(List<Products> productsList) {
        this.productsList = productsList;
    }
}
