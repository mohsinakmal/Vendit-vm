package com.ys.vendingif.DbModel;

public class Products {

    String id,productId,name, sellingPrice, discountedPrice = "0.00", buyingPrice, description, subTitle,catId,lane;
    int quantity,freeProductQty, selectedQty = 0, totalSelectionAllowed = 0;
    boolean isFreeProduct, isActive;
    int productStatus = 0;
    int image;
    public Products(String id, String productId, String name, int image, String sellingPrice, String description, String lane, int quantity) {
        this.id = id;
        this.productId = productId;
        this.name = name;
        this.image = image;
        this.sellingPrice = sellingPrice;
        this.description = description;
        this.lane = lane;
        this.quantity = quantity;
    }

    public Products(String catId,String id,String name, String sellingPrice, String lane, int quantity, int image,boolean isActive) {
        this.catId = catId;
        this.id = id;
        this.name = name;
        this.sellingPrice = sellingPrice;
        this.lane = lane;
        this.quantity = quantity;
        this.image = image;
        this.isActive = isActive;
    }
    public Products(String id,String name, String sellingPrice, String lane, int quantity, int image,boolean isActive) {
        this.catId = catId;
        this.id = id;
        this.name = name;
        this.sellingPrice = sellingPrice;
        this.lane = lane;
        this.quantity = quantity;
        this.image = image;
        this.isActive = isActive;
    }

     public Products(String name, String sellingPrice, String lane, int quantity, int image,boolean isActive) {

        this.name = name;
        this.sellingPrice = sellingPrice;
        this.lane = lane;
        this.quantity = quantity;
        this.image = image;
        this.isActive = isActive;
    }

    public Products(String catId, int productStatus) {
        this.catId = catId;
        this.productStatus = productStatus;
    }

    public Products(int productStatus) {
        this.productStatus = productStatus;
    }

    public Products() {
    }

    public String getCatId() {
        return catId;
    }

    public void setCatId(String catId) {
        this.catId = catId;
    }

    public int getSelectedQty() {
        return selectedQty;
    }

    public void setSelectedQty(int selectedQty) {
        this.selectedQty = selectedQty;
    }

    public boolean isFreeProduct() {
        return isFreeProduct;
    }

    public boolean getFreeProduct() {
        return isFreeProduct;
    }

    public void setFreeProduct(boolean freeProduct) {
        this.isFreeProduct = freeProduct;
    }

    public int getFreeProductQty() {
        return freeProductQty;
    }

    public void setFreeProductQty(int freeProductQty) {
        this.freeProductQty = freeProductQty;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public String getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(String sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLane() {
        return lane;
    }

    public void setLane(String lane) {
        this.lane = lane;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getTotalSelectionAllowed() {
        return totalSelectionAllowed;
    }

    public void setTotalSelectionAllowed(int totalQty) {
        this.totalSelectionAllowed = totalQty;
    }

    public String getBuyingPrice() {
        return buyingPrice;
    }

    public void setBuyingPrice(String buyingPrice) {
        this.buyingPrice = buyingPrice;
    }

    public String getDiscountedPrice() {
        return discountedPrice;
    }

    public void setDiscountedPrice(String discountedPrice) {
        this.discountedPrice = discountedPrice;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public int getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(int productStatus) {
        this.productStatus = productStatus;
    }
}
