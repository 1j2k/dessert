package com.hsxy.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Component;

@Component
@EnableWebSecurity
public class WebSecurityConfig {
    @Bean
    public UserDetailsService userDetailsService(){
        InMemoryUserDetailsManager manager=new InMemoryUserDetailsManager();
        manager.createUser(
                User.builder()
                        .username("ada")
                        .password("{noop}123")
                        .roles("normal","admin").build()
        );
        manager.createUser(
                User.builder()
                        .username("bob")
                        .password("{noop}123")
                        .roles("vip").build()
        );
        return manager;
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http.authorizeHttpRequests(
                authorize->authorize
                        .requestMatchers("/css/**","/js/**","/image/**")
                        .permitAll()
                        .requestMatchers("/normal").hasRole("normal")
                        .requestMatchers("/vip").hasRole("vip")
                        .requestMatchers("/admin").hasRole("admin")
                        .anyRequest().authenticated()
        );
        http.formLogin(
                form->form
                        .loginPage("/login")
                        .permitAll()
        );
        http.exceptionHandling(
                handling->handling
                        .accessDeniedPage("/403")
        );
        return http.build();
    }
}
