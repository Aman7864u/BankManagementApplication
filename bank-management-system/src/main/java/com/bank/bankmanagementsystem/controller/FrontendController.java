package com.bank.bankmanagementsystem.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Profile("render")
public class FrontendController {
    @GetMapping({"/login", "/register", "/dashboard", "/account", "/account/**", "/admin"})
    public String frontend() {
        return "forward:/index.html";
    }
}
