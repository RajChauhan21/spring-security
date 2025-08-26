package com.security.spring_security.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WelcomeController {


    @GetMapping()
    public String hello(){
        return "Hello and Welcome friends to new api";
    }

    @GetMapping("/csrf")
    public CsrfToken csrfToken(HttpServletRequest request){
      return (CsrfToken)  request.getAttribute("_csrf");
    }

}
