package com.zst.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/competitions")
public class CompetitionsController {

  @GetMapping
  public Map<String, Object> list() {
    Map<String, Object> resp = new HashMap<>();
    resp.put("total", 1);
    resp.put("page", 1);
    resp.put("size", 20);
    List<Map<String, Object>> items = new ArrayList<>();
    Map<String, Object> comp = new HashMap<>();
    comp.put("id", 1);
    comp.put("title", "示例竞赛：全国大学生算法竞赛");
    comp.put("summary", "示例摘要");
    comp.put("status", "PUBLISHED");
    items.add(comp);
    resp.put("items", items);
    return resp;
  }
}
