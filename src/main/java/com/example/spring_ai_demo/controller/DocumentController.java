package com.example.spring_ai_demo.controller;

import com.example.spring_ai_demo.util.DocumentReader;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/doc")
public class DocumentController {

    @Autowired
    private DocumentReader documentReader;

    private final ChatClient chatClient;

    public DocumentController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * 查看知识库中有哪些文档
     * 就像查看图书馆的图书目录
     */
    @GetMapping("/list")
    public Map<String, Object> listDocuments() {
        Map<String, Object> result = new HashMap<>();
        List<String> documents = documentReader.getAvailableDocuments();

        result.put("success", true);
        result.put("documents", documents);
        result.put("message", "发现 " + documents.size() + " 个文档，可以直接用于问答");

        return result;
    }

    /**
     * 核心功能：基于文档的智能问答
     * 就像把书给助理看，然后问他相关问题
     */
    @GetMapping("/ask")
    public Map<String, Object> askDocument(@RequestParam String document,
                                           @RequestParam String question) {

        Map<String, Object> result = new HashMap<>();

        // 1. 从知识库中取出指定的"书"
        String content = documentReader.readDocument(document);
        if (content.contains("失败")) {
            result.put("success", false);
            result.put("error", content);
            result.put("tip", "请检查文档是否存在，或查看/doc/list获取可用文档");
            return result;
        }

        // 2. 给AI明确的指令：基于这本书回答问题
        String prompt = "请你扮演一个专业的文档分析助手。请严格基于我提供的文档内容来回答问题。\n\n" +
                "文档内容如下：\n《" + document + "》\n" + content + "\n\n" +
                "我的问题是：" + question + "\n\n" +
                "回答要求：\n" +
                "1. 如果文档中有相关信息，请准确回答并注明依据\n" +
                "2. 如果文档中没有相关信息，请诚实说'文档中没有提到相关内容'\n" +
                "3. 不要使用文档之外的知识来回答问题";

        // 3. 让AI助理基于文档给出答案
        String answer = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        result.put("success", true);
        result.put("document", document);
        result.put("question", question);
        result.put("answer", answer);
        result.put("tip", "此回答严格基于文档《" + document + "》的内容");

        return result;
    }
}