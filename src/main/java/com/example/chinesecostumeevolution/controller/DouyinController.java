package com.example.chinesecostumeevolution.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpRange;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.net.ssl.HttpsURLConnection;
import java.security.cert.X509Certificate;

@RestController
@RequestMapping("/api/douyin")
public class DouyinController {

    // Pexels API 密钥
    private static final String PEXELS_API_KEY = "VhxFdCeTswa8gWJ4jC5ahSYcG7VaagWQQ4JohdAlCfCzlfJkcKWDXjO3";
    private static final String PEXELS_API_URL = "https://api.pexels.com/videos/search";

    // 视频数据模型
    private static class Video {
        private String title;
        private String author;
        private String thumbnail;
        private String videoId;
        private String url;
        private String keyword;
        private String pexelsVideoId; // Pexels 视频ID

        public Video(String title, String author, String thumbnail, String videoId, String keyword, String videoUrl) {
            this.title = title;
            this.author = author;
            this.thumbnail = thumbnail;
            this.videoId = videoId;
            this.url = videoUrl;
            this.keyword = keyword;
            this.pexelsVideoId = null;
        }

        public Video(String title, String author, String thumbnail, String videoId, String keyword, String videoUrl, String pexelsVideoId) {
            this.title = title;
            this.author = author;
            this.thumbnail = thumbnail;
            this.videoId = videoId;
            this.url = videoUrl;
            this.keyword = keyword;
            this.pexelsVideoId = pexelsVideoId;
        }

        // Getters
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public String getThumbnail() { return thumbnail; }
        public String getVideoId() { return videoId; }
        public String getUrl() { return url; }
        public String getKeyword() { return keyword; }
        public String getPexelsId() { return pexelsVideoId; }
        public String getPexelsVideoId() { return pexelsVideoId; }
    }

    // 视频列表（仅用于存储Pexels视频，不再使用本地MIXKIT视频）
    private static final List<Video> VIDEOS = new ArrayList<>();
    
    // 视频缓存，使用关键词作为键，视频列表作为值
    private static final Map<String, List<Video>> videoCache = new HashMap<>();
    
    // 视频详情缓存，使用视频ID作为键，视频对象作为值
    private static final Map<String, Video> videoDetailCache = new HashMap<>();
    
    // 图片缓存，使用关键词作为键，图片URL列表作为值
    private static final Map<String, List<String>> imageCache = new HashMap<>();
    
    // 缓存过期时间（毫秒）
    private static final long CACHE_EXPIRY = 3600000; // 1小时
    
    // 缓存时间戳，记录每个缓存的创建时间
    private static final Map<String, Long> cacheTimestamps = new HashMap<>();
    
    // 缓存大小限制
    private static final int MAX_CACHE_SIZE = 100; // 最大缓存条目数

    static {
        // 清空本地视频列表，只使用Pexels API获取视频
    }

    /**
     * 获取所有中国服装相关视频，使用SSE逐个发送视频
     * @param response HTTP响应
     */
    @GetMapping("/videos")
    public void getVideos(jakarta.servlet.http.HttpServletResponse response) {
        // System.out.println("=========================================");
        // System.out.println("[DEBUG] 开始处理视频列表请求");
        // System.out.println("[DEBUG] 获取所有中国服装相关视频");
        
        Set<String> allVideoIds = new HashSet<>(); // 用于全局去重
        
        // 设置响应头，启用SSE
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");
        
        // 定义中国服装相关的关键词
        List<String> clothingKeywords = new ArrayList<>();
        // 中文关键词
        clothingKeywords.add("中国服装");
        clothingKeywords.add("中国服饰");
        clothingKeywords.add("汉服");
        clothingKeywords.add("旗袍");
        clothingKeywords.add("唐装");
        clothingKeywords.add("中国传统服装");
        clothingKeywords.add("古装");
        clothingKeywords.add("传统服饰");
        clothingKeywords.add("中国古代服装");
        clothingKeywords.add("中国民族服装");
        clothingKeywords.add("中国古典服装");
        clothingKeywords.add("中国风服装");
        clothingKeywords.add("中式服装");
        clothingKeywords.add("中国传统服饰");
        clothingKeywords.add("中国古代服饰");
        clothingKeywords.add("中国民族服饰");
        clothingKeywords.add("中国古典服饰");
        clothingKeywords.add("中国风服饰");
        clothingKeywords.add("中式服饰");
        // 英文关键词
        clothingKeywords.add("Chinese clothing");
        clothingKeywords.add("Chinese costume");
        clothingKeywords.add("Hanfu");
        clothingKeywords.add("Cheongsam");
        clothingKeywords.add("traditional Chinese clothing");
        clothingKeywords.add("ancient Chinese clothing");
        clothingKeywords.add("Chinese traditional costume");
        clothingKeywords.add("Chinese ancient costume");
        clothingKeywords.add("Chinese ethnic clothing");
        clothingKeywords.add("Chinese traditional dress");
        clothingKeywords.add("Chinese ancient dress");
        
        try (jakarta.servlet.ServletOutputStream outputStream = response.getOutputStream()) {
            // 为每个关键词获取视频
            for (String keyword : clothingKeywords) {
                // System.out.println("[DEBUG] 使用关键词从Pexels API获取视频: " + keyword);
                List<Video> videos = fetchVideosFromPexels(keyword);
                // 过滤和去重，逐个发送视频
                for (Video video : videos) {
                    if (!allVideoIds.contains(video.getPexelsId()) && isVideoRelatedToClothing(video.getTitle())) {
                        allVideoIds.add(video.getPexelsId());
                        
                        // 发送视频数据
                        String videoJson = toJson(video);
                        outputStream.write("data: ".getBytes());
                        outputStream.write(videoJson.getBytes());
                        outputStream.write("\n\n".getBytes());
                        outputStream.flush();
                        
                        // 短暂延迟，避免发送过快
                        Thread.sleep(100);
                    }
                }
            }
            
            // 发送结束标志
            outputStream.write("event: end\n".getBytes());
            outputStream.write("data: {}".getBytes());
            outputStream.write("\n\n".getBytes());
            outputStream.flush();
            
            // System.out.println("[DEBUG] 视频列表请求处理完成，共发送: " + allVideoIds.size() + " 个视频");
            // System.out.println("=========================================");
        } catch (Exception e) {
            // System.out.println("[DEBUG] 处理视频请求时发生错误:");
            e.printStackTrace();
        }
    }
    
    /**
     * 将Video对象转换为JSON字符串
     * @param video 视频对象
     * @return JSON字符串
     */
    private String toJson(Video video) {
        return "{" +
            "\"title\":\"" + escapeJson(video.getTitle()) + "\"," +
            "\"author\":\"" + escapeJson(video.getAuthor()) + "\"," +
            "\"thumbnail\":\"" + escapeJson(video.getThumbnail()) + "\"," +
            "\"videoId\":\"" + escapeJson(video.getVideoId()) + "\"," +
            "\"url\":\"" + escapeJson(video.getUrl()) + "\"," +
            "\"keyword\":\"" + escapeJson(video.getKeyword()) + "\"" +
            "}";
    }
    
    /**
     * 转义JSON字符串中的特殊字符
     * @param str 原始字符串
     * @return 转义后的字符串
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"")
                 .replace("\\", "\\\\")
                 .replace("\n", "\\n")
                 .replace("\r", "\\r")
                 .replace("\t", "\\t");
    }
    
    /**
     * 判断视频是否与服装相关
     * @param title 视频标题
     * @return 是否与服装相关
     */
    private boolean isVideoRelatedToClothing(String title) {
        // 定义与服装相关的关键词
        List<String> clothingKeywords = new ArrayList<>();
        clothingKeywords.add("clothing");
        clothingKeywords.add("dress");
        clothingKeywords.add("costume");
        clothingKeywords.add("fashion");
        clothingKeywords.add("wear");
        clothingKeywords.add("outfit");
        clothingKeywords.add("garment");
        clothingKeywords.add("apparel");
        clothingKeywords.add("汉服");
        clothingKeywords.add("服饰");
        clothingKeywords.add("服装");
        clothingKeywords.add("旗袍");
        clothingKeywords.add("传统");
        
        // 定义与服装无关的关键词
        List<String> unrelatedKeywords = new ArrayList<>();
        unrelatedKeywords.add("trade show");
        unrelatedKeywords.add("exhibition");
        unrelatedKeywords.add("visitors");
        unrelatedKeywords.add("car");
        unrelatedKeywords.add("drive");
        unrelatedKeywords.add("fossil");
        unrelatedKeywords.add("skull");
        unrelatedKeywords.add("statue");
        
        // 转换标题为小写
        String lowerTitle = title.toLowerCase();
        
        // 检查是否包含与服装相关的关键词
        boolean hasClothingKeyword = false;
        for (String keyword : clothingKeywords) {
            if (lowerTitle.contains(keyword.toLowerCase())) {
                hasClothingKeyword = true;
                break;
            }
        }
        
        // 检查是否包含与服装无关的关键词
        boolean hasUnrelatedKeyword = false;
        for (String keyword : unrelatedKeywords) {
            if (lowerTitle.contains(keyword.toLowerCase())) {
                hasUnrelatedKeyword = true;
                break;
            }
        }
        
        // 返回结果：包含服装相关关键词且不包含无关关键词
        return hasClothingKeyword && !hasUnrelatedKeyword;
    }

    /**
     * 检查缓存是否有效
     * @param key 缓存键
     * @return 是否有效
     */
    private boolean isCacheValid(String key) {
        Long timestamp = cacheTimestamps.get(key);
        if (timestamp == null) {
            return false;
        }
        return (System.currentTimeMillis() - timestamp) < CACHE_EXPIRY;
    }
    
    /**
     * 清理过期缓存和超出大小限制的缓存
     */
    private void cleanupCache() {
        // 清理过期缓存
        long now = System.currentTimeMillis();
        List<String> expiredKeys = new ArrayList<>();
        for (Map.Entry<String, Long> entry : cacheTimestamps.entrySet()) {
            if (now - entry.getValue() > CACHE_EXPIRY) {
                expiredKeys.add(entry.getKey());
            }
        }
        
        for (String key : expiredKeys) {
            cacheTimestamps.remove(key);
            videoCache.remove(key);
            imageCache.remove(key);
            videoDetailCache.remove(key);
        }
        
        // 检查缓存大小，超出限制则移除最旧的缓存
        if (cacheTimestamps.size() > MAX_CACHE_SIZE) {
            List<Map.Entry<String, Long>> entries = new ArrayList<>(cacheTimestamps.entrySet());
            entries.sort(Map.Entry.comparingByValue());
            
            int toRemove = cacheTimestamps.size() - MAX_CACHE_SIZE;
            for (int i = 0; i < toRemove; i++) {
                String key = entries.get(i).getKey();
                cacheTimestamps.remove(key);
                videoCache.remove(key);
                imageCache.remove(key);
                videoDetailCache.remove(key);
            }
        }
    }
    
    /**
     * 从Pexels API获取视频
     * @param keyword 关键词
     * @return 视频列表
     */
    private List<Video> fetchVideosFromPexels(String keyword) {
        // 检查缓存
        if (isCacheValid(keyword) && videoCache.containsKey(keyword)) {
            // System.out.println("=========================================");
            // System.out.println("[DEBUG] 从缓存中获取视频");
            // System.out.println("[DEBUG] 关键词: " + keyword);
            return videoCache.get(keyword);
        }
        
        List<Video> videos = new ArrayList<>();
        Set<String> videoIds = new HashSet<>(); // 用于去重
        
        // System.out.println("=========================================");
        // System.out.println("[DEBUG] 开始从Pexels API获取视频");
        // System.out.println("[DEBUG] 关键词: " + keyword);
        
        try {
            // 构建Pexels API请求URL，增加视频数量到30个
            String requestUrl = PEXELS_API_URL + "?query=" + java.net.URLEncoder.encode(keyword, "UTF-8") + "&per_page=30&page=1";
            // System.out.println("[DEBUG] 请求URL: " + requestUrl);
            
            URL url = new URL(requestUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            
            // 设置请求头，包含API密钥
            connection.setRequestProperty("Authorization", PEXELS_API_KEY);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
            
            // 连接并获取响应
            connection.connect();
            int statusCode = connection.getResponseCode();
            // System.out.println("[DEBUG] Pexels API 响应状态码: " + statusCode);
            
            if (statusCode == 200) {
                // 读取响应数据
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    
                    // 解析JSON响应
                    org.json.JSONObject jsonResponse = new org.json.JSONObject(response.toString());
                    org.json.JSONArray videosArray = jsonResponse.getJSONArray("videos");
                    // System.out.println("[DEBUG] Pexels API 返回的视频数量: " + videosArray.length());
                    
                    // 处理每个视频
                    for (int i = 0; i < videosArray.length(); i++) {
                        org.json.JSONObject videoObj = videosArray.getJSONObject(i);
                        
                        // 获取视频基本信息
                        int pexelsIdInt = videoObj.getInt("id");
                        String pexelsId = String.valueOf(pexelsIdInt);
                        
                        // 去重
                        if (videoIds.contains(pexelsId)) {
                            // System.out.println("[DEBUG] 视频已存在，跳过: " + pexelsId);
                            continue;
                        }
                        
                        // 添加到去重集合
                        videoIds.add(pexelsId);
                        
                        String title = "";
                        if (videoObj.has("title")) {
                            title = videoObj.getString("title");
                        } else if (videoObj.has("url")) {
                            // 如果没有title字段，使用url作为标题
                            title = videoObj.getString("url");
                        } else {
                            // 如果都没有，使用默认标题
                            title = "Pexels Video " + pexelsId;
                        }
                        String author = "Unknown";
                        if (videoObj.has("user")) {
                            org.json.JSONObject userObj = videoObj.getJSONObject("user");
                            if (userObj.has("name")) {
                                author = userObj.getString("name");
                            }
                        }
                        
                        // 获取缩略图
                        String thumbnail = "";
                        if (videoObj.has("video_pictures")) {
                            org.json.JSONArray picturesArray = videoObj.getJSONArray("video_pictures");
                            if (picturesArray.length() > 0) {
                                org.json.JSONObject pictureObj = picturesArray.getJSONObject(0);
                                if (pictureObj.has("picture")) {
                                    thumbnail = pictureObj.getString("picture");
                                }
                            }
                        } else if (videoObj.has("image")) {
                            // 如果没有video_pictures字段，使用image字段作为缩略图
                            thumbnail = videoObj.getString("image");
                        }
                        
                        // 获取视频URL（选择合适的分辨率）
                        String videoUrl = "";
                        if (videoObj.has("video_files")) {
                            org.json.JSONArray videoFilesArray = videoObj.getJSONArray("video_files");
                            if (videoFilesArray.length() > 0) {
                                // 选择中等分辨率视频，平衡质量和加载速度
                                int targetWidth = 1280; // 1080p
                                int closestWidth = Integer.MAX_VALUE;
                                String bestVideoUrl = "";
                                
                                for (int j = 0; j < videoFilesArray.length(); j++) {
                                    org.json.JSONObject fileObj = videoFilesArray.getJSONObject(j);
                                    if (fileObj.has("width") && fileObj.has("link")) {
                                        try {
                                            int width = fileObj.getInt("width");
                                            if (Math.abs(width - targetWidth) < Math.abs(closestWidth - targetWidth)) {
                                                closestWidth = width;
                                                bestVideoUrl = fileObj.getString("link");
                                            }
                                        } catch (Exception e) {
                                            // 忽略解析错误
                                        }
                                    }
                                }
                                
                                if (!bestVideoUrl.isEmpty()) {
                                    videoUrl = bestVideoUrl;
                                } else {
                                    // 如果没有找到合适的，选择分辨率最高的
                                    int maxWidth = 0;
                                    for (int j = 0; j < videoFilesArray.length(); j++) {
                                        org.json.JSONObject fileObj = videoFilesArray.getJSONObject(j);
                                        if (fileObj.has("width") && fileObj.has("link")) {
                                            try {
                                                int width = fileObj.getInt("width");
                                                if (width > maxWidth) {
                                                    maxWidth = width;
                                                    videoUrl = fileObj.getString("link");
                                                }
                                            } catch (Exception e) {
                                                // 忽略解析错误
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                        // 创建视频对象
                        if (!videoUrl.isEmpty()) {
                            Video video = new Video(
                                title,
                                author,
                                thumbnail,
                                "pexels-" + pexelsId,
                                keyword,
                                videoUrl,
                                pexelsId
                            );
                            videos.add(video);
                            // System.out.println("[DEBUG] 添加视频: " + title + " (pexels-" + pexelsId + ")");
                        }
                    }
                }
            } else {
                // System.out.println("[DEBUG] Pexels API 请求失败，状态码: " + statusCode);
                // 打印响应错误信息
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getErrorStream(), "UTF-8"))) {
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    // System.out.println("[DEBUG] 错误信息: " + errorResponse.toString());
                }
            }
                    
            connection.disconnect();
        } catch (Exception e) {
            // System.out.println("[DEBUG] 从Pexels API获取视频时发生错误:");
            e.printStackTrace();
        }
        
        System.out.println("[DEBUG] 从Pexels API获取视频完成，共获取: " + videos.size() + " 个视频");
        System.out.println("=========================================");
        
        // 存储到缓存
        if (!videos.isEmpty()) {
            videoCache.put(keyword, videos);
            cacheTimestamps.put(keyword, System.currentTimeMillis());
            System.out.println("[DEBUG] 视频已缓存: " + keyword);
            // 清理缓存
            cleanupCache();
        }
        
        return videos;
    }

    /**
     * 代理视频请求，支持Range请求
     * @param videoId 视频ID
     * @param request HTTP请求
     * @param response HTTP响应
     * @throws IOException
     */
    @GetMapping("/video/{videoId}")
    public void proxyVideo(@PathVariable String videoId, HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws IOException {
        // 打印调试信息：请求开始
        System.out.println("=========================================");
        System.out.println("[DEBUG] 开始处理视频请求");
        System.out.println("[DEBUG] 视频ID: " + videoId);
        System.out.println("[DEBUG] 请求方法: " + request.getMethod());
        System.out.println("[DEBUG] 请求URL: " + request.getRequestURL());
        System.out.println("[DEBUG] 请求参数: " + request.getQueryString());
        
        // 查找视频信息
        Video video = null;
        
        // 检查缓存
        if (isCacheValid(videoId) && videoDetailCache.containsKey(videoId)) {
            System.out.println("[DEBUG] 从缓存中获取视频详情");
            video = videoDetailCache.get(videoId);
        } else {
            // 只处理Pexels视频
            if (videoId.startsWith("pexels-")) {
                // 从Pexels API获取视频信息
                String pexelsId = videoId.substring(7); // 去掉"pexels-"前缀
                try {
                    // 构建Pexels API请求URL获取视频详情
                    String requestUrl = "https://api.pexels.com/videos/videos/" + pexelsId;
                    URL url = new URL(requestUrl);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestProperty("Authorization", PEXELS_API_KEY);
                    connection.connect();
                    
                    if (connection.getResponseCode() == 200) {
                        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                            StringBuilder responseBuilder = new StringBuilder();
                            String line;
                            while ((line = reader.readLine()) != null) {
                                responseBuilder.append(line);
                            }
                            
                            org.json.JSONObject videoObj = new org.json.JSONObject(responseBuilder.toString());
                            
                            // 获取视频基本信息
                            String title = "";
                            if (videoObj.has("title")) {
                                title = videoObj.getString("title");
                            } else if (videoObj.has("url")) {
                                // 如果没有title字段，使用url作为标题
                                title = videoObj.getString("url");
                            } else {
                                // 如果都没有，使用默认标题
                                title = "Pexels Video " + pexelsId;
                            }
                            String author = "Unknown";
                            if (videoObj.has("user")) {
                                org.json.JSONObject userObj = videoObj.getJSONObject("user");
                                if (userObj.has("name")) {
                                    author = userObj.getString("name");
                                }
                            }
                            
                            // 获取缩略图
                            String thumbnail = "";
                            if (videoObj.has("video_pictures")) {
                                org.json.JSONArray picturesArray = videoObj.getJSONArray("video_pictures");
                                if (picturesArray.length() > 0) {
                                    org.json.JSONObject pictureObj = picturesArray.getJSONObject(0);
                                    if (pictureObj.has("picture")) {
                                        thumbnail = pictureObj.getString("picture");
                                    }
                                }
                            } else if (videoObj.has("image")) {
                                // 如果没有video_pictures字段，使用image字段作为缩略图
                                thumbnail = videoObj.getString("image");
                            }
                            
                            // 获取视频URL（选择合适的分辨率）
                            String videoUrl = "";
                            if (videoObj.has("video_files")) {
                                org.json.JSONArray videoFilesArray = videoObj.getJSONArray("video_files");
                                if (videoFilesArray.length() > 0) {
                                    // 选择中等分辨率视频，平衡质量和加载速度
                                    int targetWidth = 1280; // 1080p
                                    int closestWidth = Integer.MAX_VALUE;
                                    String bestVideoUrl = "";
                                    
                                    for (int j = 0; j < videoFilesArray.length(); j++) {
                                        org.json.JSONObject fileObj = videoFilesArray.getJSONObject(j);
                                        if (fileObj.has("width") && fileObj.has("link")) {
                                            try {
                                                int width = fileObj.getInt("width");
                                                if (Math.abs(width - targetWidth) < Math.abs(closestWidth - targetWidth)) {
                                                    closestWidth = width;
                                                    bestVideoUrl = fileObj.getString("link");
                                                }
                                            } catch (Exception e) {
                                                // 忽略解析错误
                                            }
                                        }
                                    }
                                    
                                    if (!bestVideoUrl.isEmpty()) {
                                        videoUrl = bestVideoUrl;
                                    } else {
                                        // 如果没有找到合适的，选择分辨率最高的
                                        int maxWidth = 0;
                                        for (int j = 0; j < videoFilesArray.length(); j++) {
                                            org.json.JSONObject fileObj = videoFilesArray.getJSONObject(j);
                                            if (fileObj.has("width") && fileObj.has("link")) {
                                                try {
                                                    int width = fileObj.getInt("width");
                                                    if (width > maxWidth) {
                                                        maxWidth = width;
                                                        videoUrl = fileObj.getString("link");
                                                    }
                                                } catch (Exception e) {
                                                    // 忽略解析错误
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            
                            if (!videoUrl.isEmpty()) {
                                video = new Video(title, author, thumbnail, videoId, "Pexels", videoUrl, pexelsId);
                                // 存储到缓存
                                videoDetailCache.put(videoId, video);
                                cacheTimestamps.put(videoId, System.currentTimeMillis());
                                System.out.println("[DEBUG] 视频详情已缓存: " + videoId);
                            }
                        }
                    }
                    connection.disconnect();
                } catch (Exception e) {
                    System.out.println("[DEBUG] 从Pexels API获取视频详情时发生错误:");
                    e.printStackTrace();
                }
            } else {
                // 不是Pexels视频，返回404
                System.out.println("[DEBUG] 不是Pexels视频: " + videoId);
                response.setStatus(404);
                response.getWriter().write("Only Pexels videos are supported");
                return;
            }
        }
        
        if (video == null) {
            System.out.println("[DEBUG] 视频未找到: " + videoId);
            response.setStatus(404);
            response.getWriter().write("Video not found");
            return;
        }
        
        // 构建视频URL
        String videoUrl = video.getUrl();
        System.out.println("[DEBUG] 视频原始URL: " + videoUrl);
        
        // 检查URL是否有效
        if (videoUrl.startsWith("https://")) {
            // 创建HTTP连接
            URL url = new URL(videoUrl);
            HttpURLConnection connection = null;
            
            try {
                // 信任所有SSL证书，解决SSL错误
                HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
                SSLContext sslContext = SSLContext.getInstance("SSL");
                sslContext.init(null, new TrustManager[]{new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return null; }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                }}, new java.security.SecureRandom());
                HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
                
                connection = (HttpURLConnection) url.openConnection();
                
                // 模拟浏览器请求头
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
                
                // 处理Range请求
                String rangeHeader = request.getHeader("Range");
                if (rangeHeader != null) {
                    connection.setRequestProperty("Range", rangeHeader);
                    System.out.println("[DEBUG] 处理Range请求: " + rangeHeader);
                }
                
                connection.connect();
                
                // 获取响应状态码
                int statusCode = connection.getResponseCode();
                System.out.println("[DEBUG] 视频服务器响应状态码: " + statusCode);
                
                // 设置响应状态码
                response.setStatus(statusCode);
                
                // 复制响应头
                java.util.Map<String, java.util.List<String>> responseHeaders = connection.getHeaderFields();
                for (java.util.Map.Entry<String, java.util.List<String>> entry : responseHeaders.entrySet()) {
                    if (entry.getKey() != null && !entry.getKey().equals("X-Frame-Options") && !entry.getKey().equals("Content-Security-Policy")) {
                        for (String value : entry.getValue()) {
                            response.addHeader(entry.getKey(), value);
                        }
                    }
                }
                
                // 确保设置了CORS头
                response.setHeader("Access-Control-Allow-Origin", "http://localhost:5173");
                response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
                response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, Range");
                response.setHeader("Access-Control-Expose-Headers", "Content-Length, Content-Range, Content-Type");
                
                // 确保设置了正确的Content-Type
                if (response.getHeader("Content-Type") == null) {
                    response.setHeader("Content-Type", "video/mp4");
                    System.out.println("[DEBUG] 设置默认Content-Type: video/mp4");
                }
                
                // 流式传输视频数据
                try (InputStream inputStream = connection.getInputStream();
                     jakarta.servlet.ServletOutputStream outputStream = response.getOutputStream()) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                    outputStream.flush();
                } catch (Exception e) {
                    System.out.println("[DEBUG] 处理视频请求时发生错误:");
                    e.printStackTrace();
                    try {
                        response.setStatus(500);
                        response.getWriter().write("Error proxying video");
                    } catch (Exception ex) {
                        // 忽略
                    }
                }
            } catch (Exception e) {
                System.out.println("[DEBUG] 创建连接时发生错误:");
                e.printStackTrace();
                try {
                    response.setStatus(500);
                    response.getWriter().write("Error creating connection");
                } catch (Exception ex) {
                    // 忽略
                }
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        } else {
            // 无效的视频URL
            System.out.println("[DEBUG] 无效的视频URL: " + videoUrl);
            response.setStatus(404);
            response.getWriter().write("Invalid video URL");
        }
        
        System.out.println("[DEBUG] 视频请求处理完成");
        System.out.println("=========================================");
    }
    
    /**
     * 获取中国服饰相关图片列表，使用SSE逐个发送图片URL
     * @param response HTTP响应
     */
    @GetMapping("/images")
    public void getImages(jakarta.servlet.http.HttpServletResponse response) {
        System.out.println("=========================================");
        System.out.println("[DEBUG] 开始处理图片列表请求");
        
        Set<String> imageUrls = new HashSet<>(); // 用于去重
        
        // 设置响应头，启用SSE
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");
        
        // 定义中国服装相关的关键词
        List<String> clothingKeywords = new ArrayList<>();
        // 中文关键词
        clothingKeywords.add("中国服装");
        clothingKeywords.add("中国服饰");
        clothingKeywords.add("汉服");
        clothingKeywords.add("旗袍");
        clothingKeywords.add("唐装");
        clothingKeywords.add("中国传统服装");
        clothingKeywords.add("古装");
        clothingKeywords.add("传统服饰");
        clothingKeywords.add("中国古代服装");
        clothingKeywords.add("中国民族服装");
        clothingKeywords.add("中国古典服装");
        clothingKeywords.add("中国风服装");
        clothingKeywords.add("中式服装");
        clothingKeywords.add("中国传统服饰");
        clothingKeywords.add("中国古代服饰");
        clothingKeywords.add("中国民族服饰");
        clothingKeywords.add("中国古典服饰");
        clothingKeywords.add("中国风服饰");
        clothingKeywords.add("中式服饰");
        // 英文关键词
        clothingKeywords.add("Chinese clothing");
        clothingKeywords.add("Chinese costume");
        clothingKeywords.add("Hanfu");
        clothingKeywords.add("Cheongsam");
        clothingKeywords.add("traditional Chinese clothing");
        clothingKeywords.add("ancient Chinese clothing");
        clothingKeywords.add("Chinese traditional costume");
        clothingKeywords.add("Chinese ancient costume");
        clothingKeywords.add("Chinese ethnic clothing");
        clothingKeywords.add("Chinese traditional dress");
        clothingKeywords.add("Chinese ancient dress");
        
        try (jakarta.servlet.ServletOutputStream outputStream = response.getOutputStream()) {
            // 为每个关键词获取图片
            for (String keyword : clothingKeywords) {
                System.out.println("[DEBUG] 使用关键词从Pexels API获取图片: " + keyword);
                List<String> keywordImages = fetchImagesFromPexels(keyword);
                // 去重并逐个发送图片URL
                for (String imageUrl : keywordImages) {
                    if (!imageUrls.contains(imageUrl)) {
                        imageUrls.add(imageUrl);
                        
                        // 发送图片数据
                        String imageJson = "{\"url\":\"" + escapeJson(imageUrl) + "\"}";
                        outputStream.write("data: ".getBytes());
                        outputStream.write(imageJson.getBytes());
                        outputStream.write("\n\n".getBytes());
                        outputStream.flush();
                        
                        // 短暂延迟，避免发送过快
                        Thread.sleep(50);
                    }
                }
            }
            
            // 发送结束标志
            outputStream.write("event: end\n".getBytes());
            outputStream.write("data: {}".getBytes());
            outputStream.write("\n\n".getBytes());
            outputStream.flush();
            
            System.out.println("[DEBUG] 图片列表请求处理完成，共发送: " + imageUrls.size() + " 张图片");
            System.out.println("=========================================");
        } catch (Exception e) {
            System.out.println("[DEBUG] 处理图片请求时发生错误:");
            e.printStackTrace();
        }
    }
    
    /**
     * 从Pexels API获取图片
     * @param keyword 关键词
     * @return 图片URL列表
     */
    private List<String> fetchImagesFromPexels(String keyword) {
        // 检查缓存
        if (isCacheValid(keyword) && imageCache.containsKey(keyword)) {
            System.out.println("=========================================");
            System.out.println("[DEBUG] 从缓存中获取图片");
            System.out.println("[DEBUG] 关键词: " + keyword);
            return imageCache.get(keyword);
        }
        
        List<String> images = new ArrayList<>();
        
        System.out.println("=========================================");
        System.out.println("[DEBUG] 开始从Pexels API获取图片");
        System.out.println("[DEBUG] 关键词: " + keyword);
        
        try {
            // 构建Pexels API请求URL
            String requestUrl = "https://api.pexels.com/v1/search?query=" + java.net.URLEncoder.encode(keyword, "UTF-8") + "&per_page=15&page=1";
            System.out.println("[DEBUG] 请求URL: " + requestUrl);
            
            URL url = new URL(requestUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            
            // 设置请求头，包含API密钥
            connection.setRequestProperty("Authorization", PEXELS_API_KEY);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
            
            // 连接并获取响应
            connection.connect();
            int statusCode = connection.getResponseCode();
            // System.out.println("[DEBUG] Pexels API 响应状态码: " + statusCode);
            
            if (statusCode == 200) {
                // 读取响应数据
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    
                    // 解析JSON响应
                    org.json.JSONObject jsonResponse = new org.json.JSONObject(response.toString());
                    org.json.JSONArray photosArray = jsonResponse.getJSONArray("photos");
                    System.out.println("[DEBUG] Pexels API 返回的图片数量: " + photosArray.length());
                    
                    // 处理每个图片
                    for (int i = 0; i < photosArray.length(); i++) {
                        org.json.JSONObject photoObj = photosArray.getJSONObject(i);
                        if (photoObj.has("src")) {
                            org.json.JSONObject srcObj = photoObj.getJSONObject("src");
                            if (srcObj.has("original")) {
                                String imageUrl = srcObj.getString("original");
                                images.add(imageUrl);
                                System.out.println("[DEBUG] 添加图片: " + imageUrl);
                            }
                        }
                    }
                }
            } else {
                System.out.println("[DEBUG] Pexels API 请求失败，状态码: " + statusCode);
                // 打印响应错误信息
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getErrorStream(), "UTF-8"))) {
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    System.out.println("[DEBUG] 错误信息: " + errorResponse.toString());
                }
            }
            
            connection.disconnect();
        } catch (Exception e) {
            System.out.println("[DEBUG] 从Pexels API获取图片时发生错误:");
            e.printStackTrace();
        }
        
        System.out.println("[DEBUG] 从Pexels API获取图片完成，共获取: " + images.size() + " 张图片");
        System.out.println("=========================================");
        
        // 存储到缓存
        if (!images.isEmpty()) {
            imageCache.put(keyword, images);
            cacheTimestamps.put(keyword, System.currentTimeMillis());
            System.out.println("[DEBUG] 图片已缓存: " + keyword);
            // 清理缓存
            cleanupCache();
        }
        
        return images;
    }

}
