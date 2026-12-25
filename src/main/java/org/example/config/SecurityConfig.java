package org.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        // specific rules first, because "/posts/*" would also match "/posts/create"
                        .requestMatchers("/posts/create", "/posts/*/edit","/posts/*/edits", "/posts/*/delete", "/posts/*/tags")
                        .hasAnyRole("AUTHOR", "ADMIN")
                        .requestMatchers("/tags/**").hasRole("ADMIN")
                        .requestMatchers("/comments/**").hasAnyRole("AUTHOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/posts/*/comments").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/posts", "/posts/*", "/login", "/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/register").permitAll()
                        .requestMatchers("/posts/check-role").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/posts")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/posts")
                        .permitAll());
        return http.build();
    }
}
