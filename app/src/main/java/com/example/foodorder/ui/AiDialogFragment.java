package com.example.foodorder.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.foodorder.MainActivity;
import com.example.foodorder.R;
import com.example.foodorder.utils.AiHelper;
import org.json.JSONArray;
import org.json.JSONObject;

public class AiDialogFragment extends DialogFragment {

    private EditText etInput;
    private Button btnSend, btnAddCart;
    private ProgressBar progressBar;
    private TextView tvResult;
    private String lastRecommendResult;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_ai_helper, container, false);

        etInput = view.findViewById(R.id.et_ai_input);
        btnSend = view.findViewById(R.id.btn_ai_send);
        btnAddCart = view.findViewById(R.id.btn_ai_add_cart);
        progressBar = view.findViewById(R.id.progress_ai);
        tvResult = view.findViewById(R.id.tv_ai_result);

        btnSend.setOnClickListener(v -> {
            android.util.Log.d("AiDialog", "发送按钮被点击");
            String userInput = etInput.getText().toString().trim();
            android.util.Log.d("AiDialog", "输入内容长度：" + userInput.length());
            android.util.Log.d("AiDialog", "输入内容：" + userInput);
            if (userInput.isEmpty()) {
                android.util.Log.e("AiDialog", "输入为空，拦截");
                Toast.makeText(getContext(), "请输入你的需求", Toast.LENGTH_SHORT).show();
                return;
            }
            android.util.Log.d("AiDialog", "准备调用 callAi");
            callAi(userInput);
        });

        btnAddCart.setOnClickListener(v -> {
            android.util.Log.d("AiDialog", "一键加购按钮被点击");
            if (lastRecommendResult == null) {
                Toast.makeText(getContext(), "暂无推荐结果", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                JSONObject obj = new JSONObject(lastRecommendResult);
                JSONArray recommend = obj.getJSONArray("recommend");
                MainActivity activity = (MainActivity) getActivity();
                if (activity == null) {
                    Toast.makeText(getContext(), "无法获取 Activity", Toast.LENGTH_SHORT).show();
                    return;
                }
                for (int i = 0; i < recommend.length(); i++) {
                    String dishName = recommend.getString(i);
                    android.util.Log.d("AiDialog", "添加菜品：" + dishName);
                    activity.addDishByName(dishName);
                }
                Toast.makeText(getContext(), "✅ 已添加所有推荐菜品到购物车", Toast.LENGTH_SHORT).show();
                dismiss();
            } catch (Exception e) {
                android.util.Log.e("AiDialog", "加购失败", e);
                Toast.makeText(getContext(), "加入购物车失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            android.view.WindowManager.LayoutParams params = getDialog().getWindow().getAttributes();
            params.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.92);
            params.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.8);
            getDialog().getWindow().setAttributes(params);
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    private void callAi(String userInput) {
        android.util.Log.d("AiDialog", "callAi 被调用，输入：" + userInput);
        progressBar.setVisibility(View.VISIBLE);
        btnSend.setEnabled(false);
        tvResult.setVisibility(View.GONE);
        btnAddCart.setVisibility(View.GONE);

        // ✅ 从 MainActivity 获取真实菜单
        MainActivity activity = (MainActivity) getActivity();
        if (activity == null) {
            progressBar.setVisibility(View.GONE);
            btnSend.setEnabled(true);
            Toast.makeText(getContext(), "获取菜单数据失败", Toast.LENGTH_SHORT).show();
            return;
        }
        String menuJson = activity.getMenuJsonForAi();
        android.util.Log.d("AiDialog", "菜单数据长度：" + menuJson.length());

        AiHelper aiHelper = new AiHelper();
        android.util.Log.d("AiDialog", "准备调用 AiHelper.getRecommendation");
        aiHelper.getRecommendation(userInput, menuJson, new AiHelper.AiCallback() {
            @Override
            public void onSuccess(String result) {
                android.util.Log.d("AiDialog", "AI 成功返回：" + result);
                progressBar.setVisibility(View.GONE);
                btnSend.setEnabled(true);
                lastRecommendResult = result;
                displayResult(result);
            }

            @Override
            public void onError(String error) {
                android.util.Log.d("AiDialog", "AI 返回错误：" + error);
                progressBar.setVisibility(View.GONE);
                btnSend.setEnabled(true);
                Toast.makeText(getContext(), "AI 出错：" + error, Toast.LENGTH_LONG).show();
                tvResult.setText("AI 暂时无法响应，请稍后重试");
                tvResult.setVisibility(View.VISIBLE);
            }
        });
    }

    private void displayResult(String jsonResult) {
        try {
            JSONObject obj = new JSONObject(jsonResult);
            JSONArray recommend = obj.getJSONArray("recommend");
            int total = obj.getInt("total");
            String reason = obj.getString("reason");

            StringBuilder sb = new StringBuilder();
            sb.append("✅ 推荐结果：\n");
            for (int i = 0; i < recommend.length(); i++) {
                sb.append("• ").append(recommend.getString(i)).append("\n");
            }
            sb.append("\n💰 参考总价：¥").append(total).append("\n");
            sb.append("💡 ").append(reason);

            tvResult.setText(sb.toString());
            tvResult.setVisibility(View.VISIBLE);
            btnAddCart.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            tvResult.setText("解析推荐结果失败：" + e.getMessage());
            tvResult.setVisibility(View.VISIBLE);
        }
    }
}