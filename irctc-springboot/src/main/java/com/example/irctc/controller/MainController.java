package com.example.irctc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "index";
    }

    @GetMapping("/booking")
    public String booking() {
        return "index";
    }

    @GetMapping("/pnr-status")
    public String pnrStatus() {
        return "index";
    }

    @GetMapping("/cancel")
    public String cancel() {
        return "index";
    }

    @GetMapping("/schedule")
    public String schedule() {
        return "index";
    }

    @GetMapping("/profile")
    public String profile() {
        return "index";
    }
}
