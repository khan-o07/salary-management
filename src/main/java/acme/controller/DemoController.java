package acme.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DemoController {
    @GetMapping(value = "/demo", produces = "text/html;charset=UTF-8")
    Resource player() {
        return new ClassPathResource("demo/player.html");
    }

    // Spring MVC handles byte ranges on Resource responses for seeking.
    @GetMapping(value = "/demo.webm", produces = "video/webm")
    Resource recording() {
        return new ClassPathResource("demo/demo.webm");
    }
}
