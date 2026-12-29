package com.example.online_examination.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({
        "/",
        "/home",
        "/login",
        "/register",
        "/exams",
        "/exam",
        "/my-results",
        "/admin"
    })
    public String forward() {
        return "forward:/index.html";
    }
}