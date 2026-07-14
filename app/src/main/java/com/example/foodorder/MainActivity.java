package com.example.foodorder;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentTransaction;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.example.foodorder.adapter.DishAdapter;
import com.example.foodorder.data.Dish;
import com.example.foodorder.ui.MenuFragment;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import com.example.foodorder.ui.CartSimpleDialog;
import android.widget.Toast;
import android.view.Menu;
import android.view.MenuItem;
import android.content.Intent;
import com.example.foodorder.ui.OrderHistoryActivity;
import android.content.Intent;
import com.example.foodorder.ui.OrderHistoryActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.foodorder.ui.AiDialogFragment;
import org.json.JSONArray;   // ⬅️ 新增
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONObject;
public class MainActivity extends AppCompatActivity implements DishAdapter.OnCartClickListener {

    private DishAdapter adapter;
    private Map<Integer, Integer> cartMap = new HashMap<>();
    private Map<Integer, Dish> dishMap = new HashMap<>();

    private CardView cartBottomBar;
    private TextView tvCartCount;
    private TextView tvCartTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cartBottomBar = findViewById(R.id.cart_bottom_bar);
        tvCartCount = findViewById(R.id.tv_cart_count);
        tvCartTotal = findViewById(R.id.tv_cart_total);

        cartBottomBar.setOnClickListener(v -> {
            showCartDetail();
        });

        if (savedInstanceState == null) {
            MenuFragment menuFragment = new MenuFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container_main, menuFragment)
                    .commit();
        }
        FloatingActionButton fabOrders = findViewById(R.id.fab_orders);
        fabOrders.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, OrderHistoryActivity.class);
            startActivity(intent);
        });
        FloatingActionButton fabAi = findViewById(R.id.fab_ai);
        fabAi.setOnClickListener(v -> {
            AiDialogFragment dialog = new AiDialogFragment();
            dialog.show(getSupportFragmentManager(), "ai_dialog");
        });
    }
    // 根据菜名查找 Dish 对象
    public Dish getDishByName(String name) {
        for (Dish dish : dishMap.values()) {
            if (dish.getName().equals(name)) {
                return dish;
            }
        }
        return null;
    }

    // 根据菜名添加到购物车
    public void addDishByName(String dishName) {
        Dish dish = getDishByName(dishName);
        if (dish != null) {
            addDishToCart(dish);
            Toast.makeText(this, "已加入购物车：" + dishName, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "未找到菜品：" + dishName, Toast.LENGTH_SHORT).show();
        }
    }

    // 内部方法：添加 Dish 对象到购物车
    private void addDishToCart(Dish dish) {
        int id = dish.getId();
        int count = cartMap.getOrDefault(id, 0) + 1;
        cartMap.put(id, count);
        if (adapter != null) adapter.updateCartCount(id, count);
        updateCartUI();
    }

    public void setAdapter(DishAdapter adapter) {
        this.adapter = adapter;
        if (adapter != null && adapter.getDishList() != null) {
            for (Dish dish : adapter.getDishList()) {
                dishMap.put(dish.getId(), dish);
            }
        }
    }

    @Override
    public void onAddClick(Dish dish) {
        int id = dish.getId();
        int count = cartMap.getOrDefault(id, 0) + 1;
        cartMap.put(id, count);
        if (adapter != null) adapter.updateCartCount(id, count);
        updateCartUI();
    }

    @Override
    public void onMinusClick(Dish dish) {
        int id = dish.getId();
        int count = cartMap.getOrDefault(id, 0);
        if (count <= 0) return;
        if (count == 1) cartMap.remove(id);
        else cartMap.put(id, count - 1);
        if (adapter != null) adapter.updateCartCount(id, count - 1);
        updateCartUI();
    }

    private void updateCartUI() {
        int totalCount = 0;
        double totalPrice = 0;
        for (Map.Entry<Integer, Integer> entry : cartMap.entrySet()) {
            Dish d = dishMap.get(entry.getKey());
            if (d != null) {
                totalCount += entry.getValue();
                totalPrice += d.getPrice() * entry.getValue();
            }
        }
        if (totalCount > 0) {
            cartBottomBar.setVisibility(View.VISIBLE);
            tvCartCount.setText("共 " + totalCount + " 件");
            tvCartTotal.setText("¥" + String.format("%.2f", totalPrice));
        } else {
            cartBottomBar.setVisibility(View.GONE);
        }
    }

    private void showCartDetail() {
        if (cartMap.isEmpty()) {
            Toast.makeText(this, "购物车是空的", Toast.LENGTH_SHORT).show();
            return;
        }

        // 构建购物车列表（带数量）
        List<Dish> cartDishList = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : cartMap.entrySet()) {
            int dishId = entry.getKey();
            int count = entry.getValue();
            Dish dish = dishMap.get(dishId);
            if (dish != null) {
                Dish clone = new Dish();
                clone.setId(dish.getId());
                clone.setName(dish.getName());
                clone.setPrice(dish.getPrice());
                clone.setQuantity(count);
                cartDishList.add(clone);
            }
        }

        // 显示底部弹窗
        CartSimpleDialog dialog = new CartSimpleDialog();
        dialog.setCartList(cartDishList);
        dialog.show(getSupportFragmentManager(), "cart_simple_dialog");
    }

    private double getTotalPrice() {
        double total = 0;
        for (Map.Entry<Integer, Integer> entry : cartMap.entrySet()) {
            Dish d = dishMap.get(entry.getKey());
            if (d != null) total += d.getPrice() * entry.getValue();
        }
        return total;
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_orders) {
            Intent intent = new Intent(this, OrderHistoryActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    // 获取完整菜单JSON字符串（供AI使用）
    public String getMenuJsonForAi() {
        JSONArray jsonArray = new JSONArray();
        for (Dish dish : dishMap.values()) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("name", dish.getName());
                obj.put("price", dish.getPrice());
                obj.put("flavor", dish.getFlavor());
                obj.put("category", dish.getCategory());
                jsonArray.put(obj);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return jsonArray.toString();
    }
}