package com.example.spring_ai_demo.util;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Component
public class DocumentReader {

    /**
     * 自动发现documents目录下的所有文档
     * 就像图书馆管理员知道书架上有哪些书一样
     */
    public List<String> getAvailableDocuments() {
        List<String> documents = new ArrayList<>();
        try {
            // 自动扫描documents目录
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:documents/*");

            for (Resource resource : resources) {
                String filename = resource.getFilename();
                if (filename != null) {
                    documents.add(filename);
                }
            }
            System.out.println("发现 " + documents.size() + " 个文档");
        } catch (Exception e) {
            System.out.println("读取文档列表时出错: " + e.getMessage());
        }
        return documents;
    }

    /**
     * 读取文档内容 - 就像从书架上取下一本书阅读
     */
    public String readDocument(String filename) {
        try {
            Resource resource = new PathMatchingResourcePatternResolver()
                    .getResource("classpath:documents/" + filename);
            String content = new String(Files.readAllBytes(Paths.get(resource.getURI())));
            System.out.println("已读取文档: " + filename + " (长度: " + content.length() + " 字符)");
            return content;
        } catch (Exception e) {
            return "❌ 文档读取失败: " + e.getMessage();
        }
    }
}