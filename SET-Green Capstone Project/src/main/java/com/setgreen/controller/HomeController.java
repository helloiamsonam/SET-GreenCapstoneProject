package com.setgreen.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, String> greetings() {
        return Map.of("name", "SET-Green scheduling API", "status", "ok");
    }
}
