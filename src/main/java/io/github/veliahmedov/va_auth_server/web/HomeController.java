package io.github.veliahmedov.va_auth_server.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
// with thymeleaf template engine, we return pages
@Controller
public class HomeController {

    @GetMapping("/")
    String home(){
        return "index";
    }

    // return login page
    @GetMapping("/login")
    String login(){
        return "login";
    }
}
