package com.example.foodorder.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.example.foodorder.data.Dish;
import com.example.foodorder.database.AppDatabase;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataLoader {
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void loadMenuData(Context context, OnDataLoadedListener listener) {
        executor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(context);
                // 检查数据库是否已有数据，有则直接返回
                List<Dish> existing = db.dishDao().getAllDishes();
                if (existing != null && !existing.isEmpty()) {
                    mainHandler.post(() -> listener.onSuccess(existing));
                    return;
                }

                // 读取 assets/menu.json
                String json = AssetUtils.readJsonFromAssets(context, "menu.json");
                Gson gson = new Gson();
                Type listType = new TypeToken<List<Dish>>(){}.getType();
                List<Dish> dishList = gson.fromJson(json, listType);

                // 让 Room 自动生成 id，并默认未收藏
                for (Dish dish : dishList) {
                    dish.setId(0);
                    dish.setIsFavorite(0);
                }
                db.dishDao().insertAll(dishList);

                // 重新查询返回
                List<Dish> newList = db.dishDao().getAllDishes();
                mainHandler.post(() -> listener.onSuccess(newList));

            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> listener.onError(e.getMessage()));
            }
        });
    }

    public interface OnDataLoadedListener {
        void onSuccess(List<Dish> dishList);
        void onError(String error);
    }
}