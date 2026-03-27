package com.gym.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;

/**
 * ImgBB文件上传工具类
 */
@Component
public class ImgBBUploader {

    @Value("${imgbb.api.key:bca48a62e1fd90fb1922e832723a02f2}")
    private String apiKey;

    @Value("${imgbb.api.url:https://api.imgbb.com/1/upload}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 上传文件到ImgBB
     *
     * @param fileData  文件字节数组
     * @param fileName  文件名
     * @return 上传后的文件URL
     * @throws IOException 上传失败
     */
    public String uploadFile(byte[] fileData, String fileName) throws IOException {
        // 构建请求体
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("key", apiKey);
        body.add("image", new ByteArrayResource(fileData) {
            @Override
            public String getFilename() {
                return fileName;
            }
        });
        if (fileName != null && !fileName.isEmpty()) {
            body.add("name", fileName);
        }

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            // 发送请求
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, requestEntity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // 解析响应
                JsonNode root = objectMapper.readTree(response.getBody());

                if (root.has("success") && root.get("success").asBoolean()) {
                    JsonNode data = root.get("data");
                    if (data != null && data.has("url")) {
                        return data.get("url").asText();
                    }
                }
            }

            throw new IOException("上传失败：响应格式错误");
        } catch (Exception e) {
            throw new IOException("上传到ImgBB失败: " + e.getMessage(), e);
        }
    }

    /**
     * 上传文件到ImgBB（带过期时间）
     *
     * @param fileData   文件字节数组
     * @param fileName   文件名
     * @param expiration 过期时间（秒）
     * @return 上传后的文件URL
     * @throws IOException 上传失败
     */
    public String uploadFile(byte[] fileData, String fileName, Integer expiration) throws IOException {
        // 构建请求体
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("key", apiKey);
        body.add("image", new ByteArrayResource(fileData) {
            @Override
            public String getFilename() {
                return fileName;
            }
        });
        if (fileName != null && !fileName.isEmpty()) {
            body.add("name", fileName);
        }
        if (expiration != null && expiration > 0) {
            body.add("expiration", expiration);
        }

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            // 发送请求
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, requestEntity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // 解析响应
                JsonNode root = objectMapper.readTree(response.getBody());

                if (root.has("success") && root.get("success").asBoolean()) {
                    JsonNode data = root.get("data");
                    if (data != null && data.has("url")) {
                        return data.get("url").asText();
                    }
                }
            }

            throw new IOException("上传失败：响应格式错误");
        } catch (Exception e) {
            throw new IOException("上传到ImgBB失败: " + e.getMessage(), e);
        }
    }
}
