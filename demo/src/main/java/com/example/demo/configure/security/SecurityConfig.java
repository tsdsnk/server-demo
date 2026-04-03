package com.example.demo.configure.security;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.configure.ApplicationConfig;
import com.example.demo.exception.JsonException;
import com.example.demo.service.AuthorizeService;
import com.example.demo.vo.response.Response;
import com.sun.org.glassfish.external.probe.provider.annotations.ProbeParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                // 配置跨域
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 前后端分离不需要csrf
                .csrf().disable()
                // 登录功能自行实现，禁用默认的
                .formLogin().disable()
                .httpBasic().disable()
                .logout().disable()
                // 无状态（使用JWT）
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
                .exceptionHandling(exceptions ->  exceptions.accessDeniedHandler(accessDeniedHandler()))

                .authorizeRequests(authz -> {
                    jwtConfig.getIgnorePath().forEach(path -> authz.antMatchers(path).permitAll());
                    authz.anyRequest().authenticated();
                })
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Collections.singletonList(applicationConfig.getFrontend()));
        config.setAllowedMethods(Arrays.asList("POST", "GET", "OPTIONS"));
        config.setAllowCredentials(true);
        config.setAllowedHeaders(Collections.singletonList("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) ->
                Response.ofException(new JsonException(ResponseStatus.UNAUTHORIZED, accessDeniedException.getMessage()));
    }

    @Bean
    public AES aes(){
        byte[] keyBytes = aseKey.getBytes(StandardCharsets.UTF_8);
        return SecureUtil.aes(keyBytes);
    }

    @Bean
    public BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    @Bean
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(authorizeService).passwordEncoder(encoder());
    }

    @Autowired
    AuthorizeService authorizeService;

    @Autowired
    ApplicationConfig applicationConfig;

    @Autowired
    private JwtConfig jwtConfig;

    @Autowired
    private JwtFilter jwtFilter;


    @Value("${application.security.aes.secret-key}")
    private String aseKey;

}
