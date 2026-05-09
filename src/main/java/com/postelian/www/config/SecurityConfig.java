package com.postelian.www.config;

import com.postelian.www.domain.user.entity.UserRoleType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // 암호화 클래스 -> 아래와 같이 등록하면 스프링에서 알아서 가져온다
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 시큐리티 role 수직적 계층화 -> 스프링 시큐리티에 어떤 계급이 높고 낮은지 알려주는 설정
    @Bean
    public RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.withRolePrefix("ROLE_")
                .role(UserRoleType.ADMIN.toString()).implies(UserRoleType.USER.toString())
                .build();
    }

    // 시큐리티 설정
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // csrf 보안 해제 (개발 환경에서 설정 시 복잡하므로 여기선 비활성화)
        http.csrf(csrf -> csrf.disable());

        // 접근 경로별 인가 설정
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/").permitAll()
                .requestMatchers("/user/join").permitAll()
                .requestMatchers("/user/update/**").hasRole("USER") // USER 이상 권한만 접근 허용
                .requestMatchers("/board/**").hasRole("USER")
                .requestMatchers("/**").permitAll());

        // 로그인 방식 설정 -> Form 로그인 방식
        http.formLogin(Customizer.withDefaults());

        return http.build();
    }

}
