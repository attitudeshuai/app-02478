package com.bookstore.config;

import com.bookstore.security.JwtAccessDeniedHandler;
import com.bookstore.security.JwtAuthenticationEntryPoint;
import com.bookstore.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security安全配置类
 * 
 * 角色权限说明：
 * - ROLE_VISITOR（游客）：仅可访问图书浏览、图书详情、分类列表接口
 * - ROLE_USER（普通用户）：可访问购物车、订单、地址、收藏相关接口
 * - ROLE_ADMIN（管理员）：仅可访问后台管理接口（用户/图书/订单管理）
 * 
 * @author bookstore
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    /**
     * 密码编码器
     * 使用BCrypt加密算法
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * 安全过滤链配置
     * 
     * 接口权限规则：
     * 1. 公开接口：登录、注册、Swagger文档
     * 2. 图书浏览接口：游客/用户/管理员都可访问（需认证）
     * 3. 购物车/订单/地址接口：仅ROLE_USER可访问
     * 4. 管理后台接口：仅ROLE_ADMIN可访问
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exception -> exception
                    .authenticationEntryPoint(authenticationEntryPoint)
                    .accessDeniedHandler(accessDeniedHandler))
            .authorizeHttpRequests(auth -> auth
                    // ========== 公开接口（无需认证） ==========
                    .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                    .requestMatchers("/swagger-ui/**", "/api-docs/**", "/swagger-ui.html").permitAll()
                    
                    // ========== 图书浏览接口（游客/用户/管理员都可访问） ==========
                    // 游客(VISITOR)、普通用户(USER)、管理员(ADMIN)都可以浏览图书
                    .requestMatchers(HttpMethod.GET, "/api/books/**").hasAnyRole("VISITOR", "USER", "ADMIN")
                    .requestMatchers(HttpMethod.GET, "/api/categories/**").hasAnyRole("VISITOR", "USER", "ADMIN")
                    
                    // ========== 购物车、订单、地址、收藏接口（仅ROLE_USER可访问） ==========
                    // 游客不能使用购物车、下单、管理地址、收藏功能
                    .requestMatchers("/api/cart/**").hasRole("USER")
                    .requestMatchers("/api/orders/**").hasRole("USER")
                    .requestMatchers("/api/addresses/**").hasRole("USER")
                    .requestMatchers("/api/favorites/**").hasRole("USER")
                    
                    // ========== 管理后台接口（仅ROLE_ADMIN可访问） ==========
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    
                    // ========== 用户信息接口（需认证） ==========
                    .requestMatchers("/api/auth/info").authenticated()
                    
                    // ========== 其他接口需要认证 ==========
                    .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }

    /**
     * CORS跨域配置
     * 允许所有来源、常用HTTP方法和所有请求头
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
