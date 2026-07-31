package com.ys.vendingif.DbModel;

public class Banners {
    String id;
    int imageUrl;
    int type;

    public Banners(String id, int url) {
        this.id = id;
        this.imageUrl = url;
    }

    public Banners(String id, int url, int type) {
        this.id = id;
        this.imageUrl = url;
        this.type = type;
    }

    public Banners(int type) {
        this.type = type;
    }

    public Banners() {
    }



    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(int imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
