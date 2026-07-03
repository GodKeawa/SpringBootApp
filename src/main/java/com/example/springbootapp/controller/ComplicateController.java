package com.example.springbootapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import javax.annotation.PostConstruct;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@Service
public class ComplicateController {

    @Autowired
    private RequestMappingHandlerMapping mapping;

    /**
     * @PostConstruct 确保在 Spring 容器初始化后自动执行注册逻辑
     */
    @PostConstruct
    public void initDynamicMapping() {
        try {
            // 1. 构建极端复杂的匹配条件 (RequestMappingInfo)
            RequestMappingInfo info = RequestMappingInfo
                    .paths("/api/v1/data/{category:[a-z]+}") // 路径正则
                    .methods(RequestMethod.POST)             // 仅支持 POST
                    .params("token", "!debug")               // 必须有 token 参数，不能有 debug 参数
                    .headers("X-Device-Type=Mobile")         // 必须有特定请求头
                    .consumes(MediaType.APPLICATION_JSON_VALUE) // 请求必须是 JSON
                    .produces(MediaType.APPLICATION_JSON_VALUE) // 响应也是 JSON
                    .build();

            // 2. 指定处理该请求的方法 (反射获取)
            // 参数为：方法名，以及该方法接收的参数类型
            Method targetMethod = MyHandler.class.getMethod("handle", String.class, Map.class);

            // 3. 注册映射
            // 参数说明：映射信息，处理类的实例，处理方法
            mapping.registerMapping(info, new MyHandler(), targetMethod);

            System.out.println(">>> 动态接口注册成功：/api/v1/data/{category}");

        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }

    /**
     * 内部类：作为处理逻辑的容器 (Handler)
     * 注意：这里不需要加 @Controller 注解，因为它是被手动注册的
     */
    public static class MyHandler {

        // 这里的参数可以配合 @PathVariable 或 @RequestBody（在方法定义时决定）
        // 但由于是手动注册，Spring 依然会根据参数类型进行标准解析
        public Map<String, Object> handle(String category, Map<String, Object> body) {
            Map<String, Object> map = new HashMap<>();
            map.put("status", "success");
            map.put("receivedCategory", category);
            map.put("receivedData", body);
            map.put("message", "Hello World!");

            return map;
        }
    }
}
