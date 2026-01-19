package com.zst.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/assets")
public class AssetsController {

  @PostMapping("/precheck")
  public Map<String, Object> precheck(@RequestBody Map<String, Object> body) {
    Map<String, Object> resp = new HashMap<>();
    resp.put("exists", false);
    resp.put("uploadId", "upload-" + System.currentTimeMillis());
    return resp;
  }
}
