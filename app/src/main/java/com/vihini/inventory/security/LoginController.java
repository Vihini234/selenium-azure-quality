package com.vihini.inventory.security;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Shows the login page. The POST /login itself is handled by Spring Security. */
@Controller
class LoginController {

    @GetMapping("/login")
    String login() {
        return "login";
    }
}
