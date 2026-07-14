package com.example.foodorder.ui;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.foodorder.R;
import com.example.foodorder.adapter.OrderHistoryAdapter;
import com.example.foodorder.data.Order;
import com.example.foodorder.database.AppDatabase;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private TextView tvEmpty;
    private OrderHistoryAdapter adapter;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        rvOrders = findViewById(R.id.rv_order_history);
        tvEmpty = findViewById(R.id.tv_order_empty);

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderHistoryAdapter(null);
        rvOrders.setAdapter(adapter);

        loadOrders();
    }

    private void loadOrders() {
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            List<Order> orders = db.orderDao().getAllOrders();
            runOnUiThread(() -> {
                if (orders == null || orders.isEmpty()) {
                    tvEmpty.setVisibility(android.view.View.VISIBLE);
                    rvOrders.setVisibility(android.view.View.GONE);
                } else {
                    tvEmpty.setVisibility(android.view.View.GONE);
                    rvOrders.setVisibility(android.view.View.VISIBLE);
                    adapter.updateData(orders);
                }
            });
        });
    }
}