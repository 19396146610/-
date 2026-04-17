package com.example.chinesecostumeevolution.controller;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.scheduling.annotation.EnableAsync;
import com.example.chinesecostumeevolution.service.ChatService;
import com.example.chinesecostumeevolution.config.RabbitMQConfig;

import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import org.json.JSONObject;

@RestController
@RequestMapping("/api/ai")
@EnableAsync
public class AIController {

    private final RabbitTemplate rabbitTemplate;
    private final RedisTemplate<String, String> redisTemplate;
    private final ChatService chatService;

    // 存储生成任务状态
    private Map<String, TaskStatus> taskStatusMap = new ConcurrentHashMap<>();

    public AIController(RabbitTemplate rabbitTemplate, RedisTemplate<String, String> redisTemplate, ChatService chatService) {
        this.rabbitTemplate = rabbitTemplate;
        this.redisTemplate = redisTemplate;
        this.chatService = chatService;
    }

    @PostMapping("/generate")
    public Map<String, Object> generate(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            // System.out.println("=========================================");
            // System.out.println("[DEBUG] 开始处理AI生成请求");
            // System.out.println("[DEBUG] 当前时间: " + new java.util.Date());
            // System.out.println("[DEBUG] 请求参数: " + request.toString());
            
            // 检查请求参数是否完整
            if (!request.containsKey("model")) {
                // System.out.println("[ERROR] 请求参数缺少model字段");
                response.put("error", "请求参数缺少model字段");
                return response;
            }
            
            if (!request.containsKey("prompt")) {
                // System.out.println("[ERROR] 请求参数缺少prompt字段");
                response.put("error", "请求参数缺少prompt字段");
                return response;
            }
            
            // System.out.println("[DEBUG] Model: " + request.get("model"));
            // System.out.println("[DEBUG] Prompt长度: " + request.get("prompt").toString().length());
            // System.out.println("[DEBUG] Prompt内容: " + request.get("prompt"));

            // 生成任务ID
            String taskId = UUID.randomUUID().toString();

            // 初始化任务状态
            TaskStatus taskStatus = new TaskStatus();
            taskStatus.setStatus("pending");
            taskStatusMap.put(taskId, taskStatus);
            // System.out.println("[DEBUG] 初始化任务状态，任务ID: " + taskId);
            // System.out.println("[DEBUG] 任务状态映射大小: " + taskStatusMap.size());

            // 构建消息
            JSONObject message = new JSONObject();
            message.put("taskId", taskId);
            message.put("userId", request.getOrDefault("userId", "anonymous"));
            message.put("prompt", request.get("prompt"));
            message.put("model", request.get("model"));

            // 保存AI任务到数据库
            chatService.saveAITask(taskId, request.getOrDefault("userId", "anonymous").toString(), request.get("prompt").toString(), request.get("model").toString());
            // System.out.println("[DEBUG] 保存AI任务到数据库，任务ID: " + taskId);

            // 发送消息到RabbitMQ队列
            // System.out.println("[DEBUG] 发送消息到RabbitMQ队列，任务ID: " + taskId);
            rabbitTemplate.convertAndSend(RabbitMQConfig.AI_EXCHANGE, RabbitMQConfig.AI_ROUTING_KEY, message.toString());

            // 返回任务ID，前端可以通过此ID查询生成状态
            response.put("status", "pending");
            response.put("taskId", taskId);
            response.put("message", "任务已提交，正在处理中");
            response.put("taskStatusUrl", "/api/ai/status/" + taskId);

            // System.out.println("[DEBUG] 任务已提交，任务ID: " + taskId);
            // System.out.println("[DEBUG] 任务状态URL: /api/ai/status/" + taskId);
            // System.out.println("=========================================");
        } catch (Exception e) {
            // 处理异常
            // System.out.println("=========================================");
            // System.out.println("[DEBUG] 提交任务失败:");
            e.printStackTrace();
            // System.out.println("=========================================");
            
            response.put("error", "Error submitting task: " + e.getMessage());
            response.put("status", "error");
        }

        return response;
    }

    // SSE 端点，用于实时接收AI回答
    @GetMapping(value = "/sse/{taskId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<org.springframework.web.servlet.mvc.method.annotation.SseEmitter> sse(@PathVariable String taskId) {
        org.springframework.web.servlet.mvc.method.annotation.SseEmitter emitter = new org.springframework.web.servlet.mvc.method.annotation.SseEmitter();

        // 启动一个线程，定期检查任务状态
        new Thread(() -> {
            try {
                while (true) {
                    // 从Redis中获取任务结果
                    try {
                        String response = redisTemplate.opsForValue().get("ai:response:" + taskId);
                        if (response != null) {
                            // 发送结果给客户端
                            emitter.send(org.springframework.web.servlet.mvc.method.annotation.SseEmitter.event()
                                    .name("message")
                                    .data(response));
                            emitter.complete();
                            break;
                        }
                    } catch (Exception e) {
                        // Redis 连接失败，继续检查内存中的任务状态
                        System.out.println("[DEBUG] Redis 连接失败，检查内存中的任务状态: " + e.getMessage());
                    }

                    // 检查任务状态
                    TaskStatus taskStatus = taskStatusMap.get(taskId);
                    if (taskStatus != null) {
                        if ("completed".equals(taskStatus.getStatus()) && taskStatus.getResponse() != null) {
                            // 发送结果给客户端
                            emitter.send(org.springframework.web.servlet.mvc.method.annotation.SseEmitter.event()
                                    .name("message")
                                    .data(taskStatus.getResponse()));
                            emitter.complete();
                            break;
                        } else if ("error".equals(taskStatus.getStatus())) {
                            emitter.send(org.springframework.web.servlet.mvc.method.annotation.SseEmitter.event()
                                    .name("error")
                                    .data(taskStatus.getError()));
                            emitter.complete();
                            break;
                        }
                    }

                    // 每1秒检查一次
                    Thread.sleep(1000);
                }
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        }).start();

        return ResponseEntity.ok()
                .header("Cache-Control", "no-cache")
                .header("Connection", "keep-alive")
                .header("X-Accel-Buffering", "no")
                .body(emitter);
    }

    @GetMapping("/status/{taskId}")
    public Map<String, Object> getTaskStatus(@PathVariable String taskId) {
        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println("=========================================");
            System.out.println("[DEBUG] 查询任务状态，任务ID: " + taskId);
            System.out.println("[DEBUG] 当前时间: " + new java.util.Date());
            
            // 从Redis中获取任务结果
            try {
                String responseFromRedis = redisTemplate.opsForValue().get("ai:response:" + taskId);
                if (responseFromRedis != null) {
                    System.out.println("[DEBUG] 从Redis中获取任务结果，任务ID: " + taskId);
                    response.put("status", "completed");
                    response.put("response", responseFromRedis);
                    System.out.println("[DEBUG] 返回任务响应，长度: " + responseFromRedis.length());
                    System.out.println("[DEBUG] 返回任务状态成功");
                    System.out.println("=========================================");
                    return response;
                }
            } catch (Exception e) {
                // Redis 连接失败，继续检查内存中的任务状态
                System.out.println("[DEBUG] Redis 连接失败，检查内存中的任务状态: " + e.getMessage());
            }

            // 检查任务是否存在于内存中
            if (!taskStatusMap.containsKey(taskId)) {
                System.out.println("[DEBUG] 任务不存在，任务ID: " + taskId);
                response.put("status", "error");
                response.put("error", "Task not found");
                System.out.println("[DEBUG] 返回错误响应: Task not found");
                System.out.println("=========================================");
                return response;
            }

            // 获取任务状态
            TaskStatus taskStatus = taskStatusMap.get(taskId);
            System.out.println("[DEBUG] 任务状态: " + taskStatus.getStatus());
            System.out.println("[DEBUG] 任务响应长度: " + (taskStatus.getResponse() != null ? taskStatus.getResponse().length() : 0));
            System.out.println("[DEBUG] 任务错误: " + taskStatus.getError());

            // 返回任务状态
            response.put("status", taskStatus.getStatus());
            if (taskStatus.getResponse() != null) {
                response.put("response", taskStatus.getResponse());
                System.out.println("[DEBUG] 返回任务响应，长度: " + taskStatus.getResponse().length());
            }
            if (taskStatus.getError() != null) {
                response.put("error", taskStatus.getError());
                System.out.println("[DEBUG] 返回任务错误: " + taskStatus.getError());
            }
            
            System.out.println("[DEBUG] 返回任务状态成功");
            System.out.println("=========================================");
        } catch (Exception e) {
            System.out.println("=========================================");
            System.out.println("[DEBUG] 查询任务状态失败:");
            e.printStackTrace();
            System.out.println("=========================================");
            response.put("status", "error");
            response.put("error", "Error querying task status: " + e.getMessage());
            System.out.println("[DEBUG] 返回错误响应: " + e.getMessage());
        }

        return response;
    }

    // 任务状态类
    private static class TaskStatus {
        private String status; // pending, completed, error
        private String response;
        private String error;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getResponse() {
            return response;
        }

        public void setResponse(String response) {
            this.response = response;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }
    }


}