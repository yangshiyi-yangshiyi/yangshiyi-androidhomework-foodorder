package com.example.foodorder.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.foodorder.R;
import com.example.foodorder.data.Dish;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DishAdapter extends RecyclerView.Adapter<DishAdapter.ViewHolder> {

    private List<Dish> dishList;
    private Map<Integer, Integer> cartCountMap = new HashMap<>();

    public interface OnCartClickListener {
        void onAddClick(Dish dish);
        void onMinusClick(Dish dish);
    }
    private OnCartClickListener listener;

    public DishAdapter(List<Dish> dishList, OnCartClickListener listener) {
        this.dishList = dishList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dish, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Dish dish = dishList.get(position);
        holder.tvName.setText(dish.getName());
        holder.tvFlavor.setText(dish.getFlavor());
        holder.tvPrice.setText("¥" + String.format("%.2f", dish.getPrice()));

        // 根据 ID 加载对应图片
        String imageName = "food_" + dish.getId();
        int resId = holder.itemView.getContext().getResources().getIdentifier(
                imageName, "drawable", holder.itemView.getContext().getPackageName());

        if (resId != 0) {
            Glide.with(holder.itemView.getContext())
                    .load(resId)
                    .placeholder(R.drawable.ic_baseline_food_bank_24)
                    .error(R.drawable.ic_baseline_food_bank_24)
                    .into(holder.ivImage);
        } else {
            holder.ivImage.setImageResource(R.drawable.ic_baseline_food_bank_24);
        }

        int count = cartCountMap.getOrDefault(dish.getId(), 0);
        holder.tvCount.setText(String.valueOf(count));

        if (count == 0) {
            holder.btnMinus.setBackgroundTintList(ColorStateList.valueOf(0xFF9E9E9E));
        } else {
            holder.btnMinus.setBackgroundTintList(ColorStateList.valueOf(0xFFFF6F00));
        }

        holder.btnAdd.setOnClickListener(v -> {
            if (listener != null) listener.onAddClick(dish);
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (listener != null) listener.onMinusClick(dish);
        });
    }

    @Override
    public int getItemCount() {
        return dishList == null ? 0 : dishList.size();
    }

    public void updateCartCount(int dishId, int newCount) {
        cartCountMap.put(dishId, newCount);
        notifyDataSetChanged();
    }

    public void updateData(List<Dish> newList) {
        this.dishList = newList;
        notifyDataSetChanged();
    }

    public List<Dish> getDishList() {
        return dishList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvFlavor, tvPrice, tvCount;
        Button btnAdd, btnMinus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_dish_image);
            tvName = itemView.findViewById(R.id.tv_dish_name);
            tvFlavor = itemView.findViewById(R.id.tv_dish_flavor);
            tvPrice = itemView.findViewById(R.id.tv_dish_price);
            tvCount = itemView.findViewById(R.id.tv_count);
            btnAdd = itemView.findViewById(R.id.btn_add);
            btnMinus = itemView.findViewById(R.id.btn_minus);
        }
    }
}