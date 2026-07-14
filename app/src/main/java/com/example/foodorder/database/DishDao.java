package com.example.foodorder.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.foodorder.data.Dish;
import java.util.List;

@Dao
public interface DishDao {
    @Insert
    void insertAll(List<Dish> dishes);

    @Query("SELECT * FROM dishes ORDER BY id")
    List<Dish> getAllDishes();

    @Query("SELECT * FROM dishes WHERE category = :category")
    List<Dish> getDishesByCategory(String category);

    @Query("SELECT * FROM dishes WHERE isFavorite = 1")
    List<Dish> getFavoriteDishes();

    @Update
    void updateDish(Dish dish);

    @Query("DELETE FROM dishes")
    void deleteAll();
}