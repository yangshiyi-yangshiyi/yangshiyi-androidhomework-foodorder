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
import com.example.foodorder.adapter.CartSimpleAdapter;
import com.example.foodorder.data.Dish;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.util.List;

public class CartSimpleDialog extends BottomSheetDialogFragment {

    private List<Dish> cartList;
    private TextView tvTotal;

    public void setCartList(List<Dish> cartList) {
        this.cartList = cartList;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_cart_simple, container, false);

        RecyclerView rvCart = view.findViewById(R.id.rv_cart_simple);
        tvTotal = view.findViewById(R.id.tv_cart_simple_total);
        Button btnCheckout = view.findViewById(R.id.btn_cart_simple_checkout);

        CartSimpleAdapter adapter = new CartSimpleAdapter(cartList);
        rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCart.setAdapter(adapter);

        // 计算总价
        double total = 0;
        if (cartList != null) {
            for (Dish dish : cartList) {
                total += dish.getPrice() * dish.getQuantity();
            }
        }
        tvTotal.setText("合计：¥" + String.format("%.2f", total));

        // 去结算按钮
        btnCheckout.setOnClickListener(v -> {
            if (getActivity() != null) {
                // 跳转到下单确认页
                android.content.Intent intent = new android.content.Intent(getActivity(), CheckoutActivity.class);
                intent.putExtra("cart_list", new java.util.ArrayList<>(cartList));
                getActivity().startActivity(intent);
                dismiss(); // 关闭弹窗
            }
        });

        return view;
    }
}