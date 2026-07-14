package com.example.foodorder.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.foodorder.R;
import com.example.foodorder.data.Dish;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private List<Dish> cartList;
    private OnCartChangeListener listener;

    public interface OnCartChangeListener {
        void onAddClick(Dish dish);
        void onMinusClick(Dish dish);
    }

    public CartAdapter(List<Dish> cartList, OnCartChangeListener listener) {
        this.cartList = cartList;
        this.listener = listener;
    }

    public void updateData(List<Dish> newList) {
        this.cartList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_dish, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Dish dish = cartList.get(position);
        holder.tvName.setText(dish.getName());
        holder.tvPrice.setText("¥" + String.format("%.2f", dish.getPrice()));
        holder.tvCount.setText(String.valueOf(dish.getQuantity())); // 需要在 Dish 类中加 quantity 字段

        holder.btnAdd.setOnClickListener(v -> {
            if (listener != null) listener.onAddClick(dish);
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (listener != null) listener.onMinusClick(dish);
        });
    }

    @Override
    public int getItemCount() {
        return cartList == null ? 0 : cartList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvCount;
        Button btnAdd, btnMinus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_cart_dish_name);
            tvPrice = itemView.findViewById(R.id.tv_cart_dish_price);
            tvCount = itemView.findViewById(R.id.tv_cart_count);
            btnAdd = itemView.findViewById(R.id.btn_cart_add);
            btnMinus = itemView.findViewById(R.id.btn_cart_minus);
        }
    }
}