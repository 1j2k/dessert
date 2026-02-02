package com.hsxy.security.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class MainController {
    @GetMapping("/index")
    public String index(){
        return "index";
    }
    @GetMapping("/normal")
    public String normal(){
        return "normal";
    }
    @GetMapping("/vip")
    public String vip(){
        return "vip";
    }
    @GetMapping("/admin")
    public String admin(){
        return "admin";
    }
    @GetMapping("/403")
    public String accessDeny(){
        return "403";
    }
}
