package com.example.foodorder.utils;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.exception.InputRequiredException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AiHelper {
    private static final String TAG = "AiHelper";
    private static final String API_KEY = "sk-ws-H.EDHLLYP.a5iZ.MEYCIQCUNM-u7NpiUVd4esdQiNcRlsG4wSkrFTLdawDjgr-mCAIhANs80ZGHQVBsVysMznguRQzEOb_e9pfNi_02gTwfnPQR"; // 替换
    private static final String MODEL_NAME = "qwen-turbo";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface AiCallback {
        void onSuccess(String result);
        void onError(String error);
    }

    public void getRecommendation(String userInput, String menuJson, AiCallback callback) {
        executor.execute(() -> {
            try {
                String prompt = buildPrompt(userInput, menuJson);
                Log.d(TAG, "Prompt: " + prompt);

                List<Message> messages = new ArrayList<>();
                messages.add(Message.builder()
                        .role(Role.USER.getValue())
                        .content(prompt)
                        .build());

                GenerationParam param = GenerationParam.builder()
                        .apiKey(API_KEY)
                        .model(MODEL_NAME)
                        .messages(messages)
                        .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                        .temperature(0.8f)   // 增加多样性
                        .build();

                Generation generation = new Generation();
                String result = generation.call(param).getOutput().getChoices().get(0).getMessage().getContent();

                Log.d(TAG, "AI 返回结果: " + result);
                mainHandler.post(() -> callback.onSuccess(result));

            } catch (NoApiKeyException e) {
                Log.e(TAG, "API Key 无效", e);
                mainHandler.post(() -> callback.onError("API Key 无效: " + e.getMessage()));
            } catch (ApiException e) {
                Log.e(TAG, "API 调用异常", e);
                mainHandler.post(() -> callback.onError("API 调用异常: " + e.getMessage()));
            } catch (InputRequiredException e) {
                Log.e(TAG, "输入参数缺失", e);
                mainHandler.post(() -> callback.onError("输入参数缺失: " + e.getMessage()));
            } catch (Exception e) {
                Log.e(TAG, "未知错误", e);
                mainHandler.post(() -> callback.onError("未知错误: " + e.getMessage()));
            }
        });
    }

    private String buildPrompt(String userInput, String menuJson) {
        return "你是一个川菜馆点餐助手。用户需求可能包含口味（辣/不辣/酸甜）、价格范围、人数等。\n" +
                "你必须严格从以下菜单列表中选择菜品，**只能推荐菜单中存在的菜**，不要虚构。\n" +
                "每次推荐尽量多样化，不要重复推荐同一组菜。\n" +
                "菜单（JSON格式，包含 name, price, flavor, category）：\n" + menuJson + "\n" +
                "用户需求：" + userInput + "\n" +
                "请根据用户需求推荐 2~3 道最适合的菜，返回 JSON 格式，不要有多余文字。\n" +
                "格式：{\"recommend\": [\"菜名1\", \"菜名2\"], \"total\": 总价, \"reason\": \"推荐理由\"}\n" +
                "推荐理由要结合用户需求说明（如：符合您的不辣要求、价格实惠等）。";
    }
}