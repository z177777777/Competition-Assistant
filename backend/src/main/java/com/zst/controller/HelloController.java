package com.zst.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HelloController {

  // Allow Vite dev server origin; adjust if you serve frontend from another origin
  @CrossOrigin(origins = "http://localhost:5173")
  @GetMapping("/api/hello")
  public Map<String, String> hello() {
    return Map.of("message", "hello from backend", "status", "ok");
  }
}
