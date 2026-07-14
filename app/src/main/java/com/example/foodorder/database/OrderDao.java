package com.example.foodorder.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.foodorder.data.Order;
import com.example.foodorder.data.OrderItem;
import java.util.List;

@Dao
public interface OrderDao {
    @Insert
    long insertOrder(Order order);  // 返回自动生成的 orderId

    @Insert
    void insertOrderItem(OrderItem orderItem);

    @Query("SELECT * FROM orders ORDER BY createTime DESC")
    List<Order> getAllOrders();

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    List<OrderItem> getOrderItemsByOrderId(int orderId);

    @Query("SELECT * FROM order_items")
    List<OrderItem> getAllOrderItems();  // 用于统计最爱菜品
    @Query("SELECT * FROM orders WHERE orderId = :orderId")
    Order getOrderById(int orderId);
}