package com.example.chinesecostumeevolution.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import com.example.chinesecostumeevolution.service.ChatService;
import com.example.chinesecostumeevolution.handler.WebSocketHandler;
import org.json.JSONObject;

import java.util.UUID;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Component
public class AIQueueListener {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ChatService chatService;

    @RabbitListener(queues = "ai.queue")
    @Async("aiTaskExecutor")
    public void processMessage(String message) {
        try {
            System.out.println("收到 AI 队列消息: " + message);

            // 解析消息
            JSONObject jsonObject = new JSONObject(message);
            String taskId = jsonObject.getString("taskId");
            String userId = jsonObject.getString("userId");

            // 处理问答
            String prompt = jsonObject.getString("prompt");
            String model = jsonObject.getString("model");

            String response;
            
            try {
                // 生成缓存键
                String cacheKey = "ai:cache:" + model + ":" + prompt.hashCode();
                // 检查缓存
                String cachedResponse = redisTemplate.opsForValue().get(cacheKey);
                
                if (cachedResponse != null) {
                    // 使用缓存的回答
                    System.out.println("使用缓存的回答，模型: " + model + "，提示: " + prompt.substring(0, Math.min(50, prompt.length())) + "...");
                    response = cachedResponse;
                } else {
                    // 调用本地 AI API 获取回答
                    response = callLocalAI(model, prompt);
                    // 缓存回答，设置过期时间为 24 小时
                    redisTemplate.opsForValue().set(cacheKey, response, 24, TimeUnit.HOURS);
                    System.out.println("生成并缓存回答，模型: " + model + "，提示: " + prompt.substring(0, Math.min(50, prompt.length())) + "...");
                }
            } catch (Exception e) {
                // Redis 连接失败，直接调用 AI API
                System.out.println("Redis 连接失败，直接调用 AI API: " + e.getMessage());
                response = callLocalAI(model, prompt);
            }

            // 创建或获取聊天会话（使用同步方法）
            String sessionId = chatService.createChatSessionSync(userId, "AI聊天会话");
            
            // 保存完整的聊天交互
            chatService.saveChatInteraction(userId, sessionId, prompt, response);
            System.out.println("[DEBUG] 保存聊天交互到数据库，会话ID: " + sessionId);

            // 更新AI任务状态
            chatService.updateAITask(taskId, response, "completed", null);
            System.out.println("[DEBUG] 更新AI任务状态为完成，任务ID: " + taskId);

            // 存储结果到 Redis，设置过期时间为 1 小时
            try {
                redisTemplate.opsForValue().set("ai:response:" + taskId, response, 3600);
                System.out.println("[DEBUG] 存储结果到 Redis，任务ID: " + taskId);
            } catch (Exception e) {
                // Redis 连接失败，跳过缓存
                System.out.println("[DEBUG] Redis 连接失败，跳过存储结果: " + e.getMessage());
            }

            // 通过 WebSocket 发送结果给客户端
            JSONObject result = new JSONObject();
            result.put("taskId", taskId);
            result.put("status", "completed");
            result.put("response", response);
            WebSocketHandler.broadcastMessage(result.toString());

            System.out.println("AI 处理完成，任务 ID: " + taskId);
        } catch (Exception e) {
            e.printStackTrace();
            // 处理异常，更新任务状态为错误
            try {
                JSONObject jsonObject = new JSONObject(message);
                String taskId = jsonObject.getString("taskId");
                String userId = jsonObject.getString("userId");
                String prompt = jsonObject.getString("prompt");
                
                // 更新AI任务状态为错误
                chatService.updateAITask(taskId, null, "error", e.getMessage());
                System.out.println("[DEBUG] 更新AI任务状态为错误，任务ID: " + taskId);
                
                // 保存聊天记录为错误状态
                chatService.saveChatRecord(userId, prompt, null, "error");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }



    // 调用 DeepSeek API 获取回答
    private String callLocalAI(String model, String prompt) {
        try {
            // 设置 DeepSeek API 的 URL
            String deepseekUrl = "https://api.deepseek.com/v1/chat/completions";
            String apiKey = "sk-371fa153f057456dbac30fe488e5cd82";
            
            System.out.println("[DEBUG] 调用 DeepSeek API，URL: " + deepseekUrl);
            System.out.println("[DEBUG] 提示: " + prompt.substring(0, Math.min(50, prompt.length())) + "...");
            
            // 构建 DeepSeek API 请求体
            JSONObject messagesArray = new JSONObject();
            messagesArray.put("role", "user");
            messagesArray.put("content", prompt);
            
            org.json.JSONArray messages = new org.json.JSONArray();
            messages.put(messagesArray);
            
            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("model", "deepseek-chat");
            jsonRequest.put("messages", messages);
            jsonRequest.put("temperature", 0.7);
            jsonRequest.put("max_tokens", 1000);
            
            System.out.println("[DEBUG] 请求体: " + jsonRequest.toString());
            
            // 发送请求
            java.net.URL url = new java.net.URL(deepseekUrl);
            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setDoOutput(true);
            connection.setConnectTimeout(30000); // 30秒超时
            connection.setReadTimeout(60000); // 60秒读取超时
            
            // 写入请求体
            try (java.io.OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonRequest.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }
            
            // 读取响应
            int responseCode = connection.getResponseCode();
            System.out.println("[DEBUG] 响应码: " + responseCode);
            
            if (responseCode == java.net.HttpURLConnection.HTTP_OK) {
                try (java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(connection.getInputStream(), "utf-8"))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine = null;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                    System.out.println("[DEBUG] 响应内容: " + response.toString());
                    
                    // 解析 DeepSeek API 响应，提取 content 字段
                    JSONObject deepseekResponse = new JSONObject(response.toString());
                    if (deepseekResponse.has("choices")) {
                        org.json.JSONArray choices = deepseekResponse.getJSONArray("choices");
                        if (choices.length() > 0) {
                            JSONObject choice = choices.getJSONObject(0);
                            if (choice.has("message")) {
                                JSONObject message = choice.getJSONObject("message");
                                if (message.has("content")) {
                                    String aiResponse = message.getString("content");
                                    System.out.println("[DEBUG] AI回答: " + aiResponse.substring(0, Math.min(100, aiResponse.length())) + "...");
                                    return aiResponse;
                                }
                            }
                        }
                    }
                    return response.toString();
                }
            } else {
                // API调用失败，返回错误信息
                System.out.println("[ERROR] API调用失败，响应码: " + responseCode);
                // 读取错误响应
                try (java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(connection.getErrorStream(), "utf-8"))) {
                    StringBuilder errorResponse = new StringBuilder();
                    String responseLine = null;
                    while ((responseLine = br.readLine()) != null) {
                        errorResponse.append(responseLine.trim());
                    }
                    System.out.println("[ERROR] API错误响应: " + errorResponse.toString());
                }
                return "抱歉，AI服务暂时不可用，请稍后再试。";
            }
        } catch (Exception e) {
            // 异常处理，返回错误信息
            System.out.println("[ERROR] 调用 DeepSeek API 失败:");
            e.printStackTrace();
            return "抱歉，AI服务暂时不可用，请稍后再试。";
        }
    }
}
