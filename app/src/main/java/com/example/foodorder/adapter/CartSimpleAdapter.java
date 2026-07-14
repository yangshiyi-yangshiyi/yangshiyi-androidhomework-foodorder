package com.example.foodorder.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.foodorder.R;
import com.example.foodorder.data.Dish;
import java.util.List;

public class CartSimpleAdapter extends RecyclerView.Adapter<CartSimpleAdapter.ViewHolder> {

    private List<Dish> cartList;

    public CartSimpleAdapter(List<Dish> cartList) {
        this.cartList = cartList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart_simple, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Dish dish = cartList.get(position);
        holder.tvName.setText(dish.getName());
        holder.tvCount.setText("× " + dish.getQuantity());
        holder.tvPrice.setText("¥" + String.format("%.2f", dish.getPrice() * dish.getQuantity()));
    }

    @Override
    public int getItemCount() {
        return cartList == null ? 0 : cartList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCount, tvPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_simple_name);
            tvCount = itemView.findViewById(R.id.tv_simple_count);
            tvPrice = itemView.findViewById(R.id.tv_simple_price);
        }
    }
}