package com.example.foodorder.data;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "dishes")
public class Dish implements Parcelable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private double price;
    private String flavor;
    private String category;
    private String imageUrl;
    private int isFavorite;
    @Ignore
    private int quantity;  // 购物车中的临时数量

    public Dish() {
    }

    @Ignore
    public Dish(String name, double price, String flavor, String category, String imageUrl, int isFavorite) {
        this.name = name;
        this.price = price;
        this.flavor = flavor;
        this.category = category;
        this.imageUrl = imageUrl;
        this.isFavorite = isFavorite;
    }

    // Parcelable 实现
    protected Dish(Parcel in) {
        id = in.readInt();
        name = in.readString();
        price = in.readDouble();
        flavor = in.readString();
        category = in.readString();
        imageUrl = in.readString();
        isFavorite = in.readInt();
        quantity = in.readInt();
    }

    public static final Creator<Dish> CREATOR = new Creator<Dish>() {
        @Override
        public Dish createFromParcel(Parcel in) {
            return new Dish(in);
        }

        @Override
        public Dish[] newArray(int size) {
            return new Dish[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(name);
        dest.writeDouble(price);
        dest.writeString(flavor);
        dest.writeString(category);
        dest.writeString(imageUrl);
        dest.writeInt(isFavorite);
        dest.writeInt(quantity);
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getFlavor() { return flavor; }
    public void setFlavor(String flavor) { this.flavor = flavor; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getIsFavorite() { return isFavorite; }
    public void setIsFavorite(int isFavorite) { this.isFavorite = isFavorite; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}