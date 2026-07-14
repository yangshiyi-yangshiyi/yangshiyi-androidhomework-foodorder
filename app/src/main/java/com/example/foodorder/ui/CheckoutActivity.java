package com.example.foodorder.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.foodorder.R;
import com.example.foodorder.adapter.CheckoutAdapter;
import com.example.foodorder.data.Dish;
import com.example.foodorder.data.Order;
import com.example.foodorder.data.OrderItem;
import com.example.foodorder.database.AppDatabase;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CheckoutActivity extends AppCompatActivity {

    private List<Dish> cartList = new ArrayList<>();
    private RecyclerView rvCheckout;
    private TextView tvTotal;
    private EditText etRemark;
    private Button btnConfirm;

    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // 接收传递过来的购物车数据
        cartList = getIntent().getParcelableArrayListExtra("cart_list");
        if (cartList == null) cartList = new ArrayList<>();

        rvCheckout = findViewById(R.id.rv_checkout_items);
        tvTotal = findViewById(R.id.tv_checkout_total);
        etRemark = findViewById(R.id.et_remark);
        btnConfirm = findViewById(R.id.btn_confirm_order);

        CheckoutAdapter adapter = new CheckoutAdapter(cartList);
        rvCheckout.setLayoutManager(new LinearLayoutManager(this));
        rvCheckout.setAdapter(adapter);

        // 计算总价
        double total = 0;
        for (Dish dish : cartList) {
            total += dish.getPrice() * dish.getQuantity();
        }
        tvTotal.setText("¥" + String.format("%.2f", total));

        btnConfirm.setOnClickListener(v -> saveOrder());
    }

    private void saveOrder() {
        String remark = etRemark.getText().toString().trim();

        // 生成订单号：FO + 时间戳
        String orderNumber = "FO" + new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(new Date());

        // 计算总价
        double totalPrice = 0;
        for (Dish dish : cartList) {
            totalPrice += dish.getPrice() * dish.getQuantity();
        }

        // 构造订单
        Order order = new Order(orderNumber, totalPrice, remark, "待接单", System.currentTimeMillis());

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            // 插入订单
            long orderId = db.orderDao().insertOrder(order);

            // 插入订单明细
            for (Dish dish : cartList) {
                OrderItem item = new OrderItem(
                        (int) orderId,
                        dish.getId(),
                        dish.getName(),
                        dish.getQuantity(),
                        dish.getPrice()
                );
                db.orderDao().insertOrderItem(item);
            }

            // 在主线程显示成功信息
            runOnUiThread(() -> {
                Toast.makeText(this, "🎉 下单成功！订单号：" + orderNumber, Toast.LENGTH_LONG).show();
                // 清空购物车
                finish(); // 返回主界面
            });
        });
    }
}