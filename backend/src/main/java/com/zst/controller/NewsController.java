package com.zst.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/api/news")
@CrossOrigin(origins = "*")
public class NewsController {
    
    // 指向 AI/Crawler 服务 (默认端口 8000)
    private static final String CRAWLER_SERVICE_URL = "http://localhost:8000/crawler/latest";
    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/latest")
    public List<NewsItem> getLatestNews() {
        try {
            // 1. 尝试从真实爬虫服务获取数据
            // 假设爬虫返回的也是一个 JSON 数组，结构与 NewsItem 类似
            ResponseEntity<NewsItem[]> response = restTemplate.getForEntity(CRAWLER_SERVICE_URL, NewsItem[].class);
            if (response.getBody() != null && response.getBody().length > 0) {
                return Arrays.asList(response.getBody());
            }
        } catch (Exception e) {
            // Log error (此处仅打印到控制台，生产环境请使用 Logger)
            System.err.println("Warning: Failed to fetch from crawler: " + e.getMessage());
            System.err.println("Falling back to mock data.");
        }

        // 2. 降级方案：如果爬虫挂了或连接不上，返回模拟数据
        return getMockData();
    }

    private List<NewsItem> getMockData() {
        LocalDate today = LocalDate.now();
        Random rand = new Random();
        
        return Arrays.asList(
            new NewsItem("【自动抓取】2026年第16届MathorCup高校数学建模挑战赛报名通知", today.toString(), "MathorCup组委会", "http://www.mathorcup.org"),
            new NewsItem("【自动抓取】Kaggle发布新赛题：LLM Prompt Recovery (Prize $200,000)", today.minusDays(rand.nextInt(3)).toString(), "Kaggle", "https://www.kaggle.com"),
            new NewsItem("【自动抓取】CCF CSP-J/S 2026 第一轮认证成绩公示", today.minusDays(1).toString(), "CCF", "https://www.noi.cn"),
            new NewsItem("【自动抓取】蓝桥杯全国软件和信息技术专业人才大赛省赛即将开始", today.minusDays(2).toString(), "蓝桥杯大赛", "https://dasai.lanqiao.cn"),
            new NewsItem("关于举办2026年互联网+大学生创新创业大赛校赛的通知", today.minusDays(5).toString(), "教务处", "https://cy.ncss.cn")
        );
    }

    record NewsItem(String title, String timestamp, String source, String link) {}
}
