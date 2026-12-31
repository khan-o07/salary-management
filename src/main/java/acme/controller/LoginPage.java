package acme.controller;

import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LoginPage {
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/login", "/demo", "/demo.webm").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/demo", "/demo.webm").permitAll()
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
            .build();
    }

    @GetMapping(value = "/login", produces = "text/html;charset=UTF-8")
    Resource login() {
        return new ClassPathResource("static/sign-in.html");
    }

    @GetMapping(value = "/login", params = "csrf", produces = "text/plain")
    String loginToken(CsrfToken token) {
        return token.getToken();
    }
}
