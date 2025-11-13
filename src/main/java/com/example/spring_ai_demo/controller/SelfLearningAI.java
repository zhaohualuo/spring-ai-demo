package com.example.spring_ai_demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/selfLearning")
public class SelfLearningAI {

    // AI的"记忆大脑" - 存储每个用户的偏好
    private Map<String, String> userPreferences = new HashMap<>();

    private final ChatClient chatClient;

    public SelfLearningAI(ChatClient.Builder chatClient) {
        this.chatClient = chatClient.build();
    }

    /**
     * 告诉AI你的偏好 - 就像教朋友如何跟你聊天
     * 示例：请用简单的语言解释，多举例子
     */
    @PostMapping("/tell")
    public String tellPreference(@RequestParam String user,
                                 @RequestParam String preference) {
        userPreferences.put(user, preference);
        return "✅ 好的，我记住了！下次我会：" + preference;
    }

    /**
     * 向AI提问 - AI会根据记忆的偏好调整回答
     */
    @PostMapping("/ask")
    public String askQuestion(@RequestParam String user,
                              @RequestParam String question) {

        // 查看这个用户的偏好记忆
        String preference = userPreferences.get(user);

        // 构建智能提示词
        String smartPrompt;
        if (preference != null) {
            smartPrompt = "用户希望：" + preference + "\n\n请回答：" + question;
        } else {
            smartPrompt = question; // 没有偏好，正常回答
        }

        // 获取AI回答
        String answer = chatClient.prompt()
                .user(smartPrompt)
                .call()
                .content();

        // 添加学习状态提示
        if (preference != null) {
            return "🎯 " + answer + "\n\n💡 [已根据你的偏好调整]";
        } else {
            return "🤖 " + answer + "\n\n💡 [告诉我你的偏好，我会回答得更好！使用 /tell 接口]";
        }
    }

    /**
     * 查看当前的学习状态（调试用）
     */
    @GetMapping("/memory")
    public Map<String, String> viewMemory() {
        return userPreferences;
    }

    /**
     * "忘记"某个用户的偏好 - 就像清除记忆
     */
    @PostMapping("/forget")
    public String forgetUser(@RequestParam String user) {
        userPreferences.remove(user);
        return "🔄 已忘记用户 " + user + " 的偏好，重新开始学习！";
    }
}
