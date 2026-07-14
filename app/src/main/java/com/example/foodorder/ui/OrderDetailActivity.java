package com.example.foodorder.ui;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.foodorder.R;
import com.example.foodorder.adapter.OrderDetailAdapter;
import com.example.foodorder.data.Order;
import com.example.foodorder.data.OrderItem;
import com.example.foodorder.database.AppDatabase;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView tvOrderNumber, tvOrderStatus, tvOrderTime, tvOrderTotal, tvRemark;
    private RecyclerView rvItems;
    private OrderDetailAdapter adapter;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        int orderId = getIntent().getIntExtra("order_id", -1);
        if (orderId == -1) {
            finish();
            return;
        }

        tvOrderNumber = findViewById(R.id.tv_detail_order_number);
        tvOrderStatus = findViewById(R.id.tv_detail_order_status);
        tvOrderTime = findViewById(R.id.tv_detail_order_time);
        tvOrderTotal = findViewById(R.id.tv_detail_order_total);
        tvRemark = findViewById(R.id.tv_detail_remark);
        rvItems = findViewById(R.id.rv_detail_items);

        rvItems.setLayoutManager(new LinearLayoutManager(this));

        loadOrderDetail(orderId);
    }

    private void loadOrderDetail(int orderId) {
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            Order order = db.orderDao().getOrderById(orderId);
            List<OrderItem> items = db.orderDao().getOrderItemsByOrderId(orderId);

            runOnUiThread(() -> {
                if (order == null) {
                    finish();
                    return;
                }

                tvOrderNumber.setText("订单号：" + order.getOrderNumber());
                tvOrderStatus.setText(order.getStatus());
                tvOrderTime.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                        .format(new Date(order.getCreateTime())));
                tvOrderTotal.setText("¥" + String.format("%.2f", order.getTotalPrice()));
                tvRemark.setText("备注：" + (order.getRemark().isEmpty() ? "无" : order.getRemark()));

                adapter = new OrderDetailAdapter(items);
                rvItems.setAdapter(adapter);
            });
        });
    }
}