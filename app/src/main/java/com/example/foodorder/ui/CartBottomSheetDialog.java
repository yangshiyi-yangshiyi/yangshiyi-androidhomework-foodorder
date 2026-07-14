package com.example.foodorder.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.foodorder.R;
import com.example.foodorder.adapter.CartAdapter;
import com.example.foodorder.data.Dish;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.util.List;
import android.content.Intent;
import java.util.ArrayList;

public class CartBottomSheetDialog extends BottomSheetDialogFragment {

    private List<Dish> cartList;
    private CartAdapter adapter;
    private TextView tvTotal;
    private OnCartChangeListener changeListener;

    // 定义监听器接口（带具体菜品操作）
    public interface OnCartChangeListener {
        void onAdd(Dish dish);
        void onMinus(Dish dish);
    }

    public void setCartList(List<Dish> cartList) {
        this.cartList = cartList;
    }

    public void setOnCartChangeListener(OnCartChangeListener listener) {
        this.changeListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_cart_detail, container, false);

        RecyclerView rvCart = view.findViewById(R.id.rv_cart_items);
        tvTotal = view.findViewById(R.id.tv_cart_dialog_total);
        Button btnCheckout = view.findViewById(R.id.btn_checkout);

        // 创建适配器，并传入监听器
        adapter = new CartAdapter(cartList, new CartAdapter.OnCartChangeListener() {
            @Override
            public void onAddClick(Dish dish) {
                if (changeListener != null) {
                    changeListener.onAdd(dish);
                }
                // 刷新总价（数据更新由外部负责，这里只刷新显示）
                refreshTotal();
            }

            @Override
            public void onMinusClick(Dish dish) {
                if (changeListener != null) {
                    changeListener.onMinus(dish);
                }
                refreshTotal();
            }
        });

        rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCart.setAdapter(adapter);

        refreshTotal();

        btnCheckout.setOnClickListener(v -> {
            // 跳转到下单确认页
            if (getActivity() != null) {
                android.content.Intent intent = new Intent(getActivity(), com.example.foodorder.ui.CheckoutActivity.class);
                intent.putParcelableArrayListExtra("cart_list", new ArrayList<>(cartList));
                getActivity().startActivity(intent);
                dismiss();
            }
        });

        return view;
    }

    // 外部调用刷新列表数据
    public void refreshData() {
        if (adapter != null) {
            adapter.updateData(cartList);
            refreshTotal();
        }
    }

    private void refreshTotal() {
        double total = 0;
        if (cartList != null) {
            for (Dish dish : cartList) {
                total += dish.getPrice() * dish.getQuantity();
            }
        }
        tvTotal.setText("合计：¥" + String.format("%.2f", total));
    }
}