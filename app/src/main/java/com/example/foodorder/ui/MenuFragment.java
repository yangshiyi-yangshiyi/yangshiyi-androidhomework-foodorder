package com.example.foodorder.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.example.foodorder.MainActivity;
import com.example.foodorder.R;
import com.example.foodorder.adapter.DishAdapter;
import com.example.foodorder.data.Dish;
import com.example.foodorder.utils.DataLoader;
import java.util.List;

public class MenuFragment extends Fragment {

    private RecyclerView rvMenu;
    private DishAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rvMenu = view.findViewById(R.id.rv_menu);

        MainActivity activity = (MainActivity) requireActivity();
        adapter = new DishAdapter(null, activity);
        rvMenu.setAdapter(adapter);
        activity.setAdapter(adapter);

        loadData();
    }

    private void loadData() {
        DataLoader.loadMenuData(requireContext(), new DataLoader.OnDataLoadedListener() {
            @Override
            public void onSuccess(List<Dish> dishList) {
                adapter.updateData(dishList);
                MainActivity activity = (MainActivity) requireActivity();
                activity.setAdapter(adapter);
            }

            @Override
            public void onError(String error) {
                android.util.Log.e("FoodOrder", "加载失败: " + error);
            }
        });
    }
}