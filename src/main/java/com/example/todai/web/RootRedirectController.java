package com.example.todai.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Redirects the application root to the Vaadin UI under /app,
 * and provides a convenient /docs redirect for Swagger UI.
 */
@Controller
public class RootRedirectController {

    @GetMapping("/")
    public String redirectRoot() {
        // Redirect root to the Vaadin UI mapping
        return "redirect:/app/";
    }

    @GetMapping("/docs")
    public String redirectDocs() {
        // Convenience path for API docs
        return "redirect:/swagger-ui/index.html";
    }
}