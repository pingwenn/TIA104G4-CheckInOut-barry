package com.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import com.admin.service.LoginAttemptService;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private LoginAttemptService loginAttemptService;
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 啟用 CSRF 保護
            .csrf().and()
            
            // 授權請求配置
            .authorizeRequests()
                // 公開訪問的路徑
                .antMatchers("/admin/login", "/css/**", "/js/**", "/images/**", "/webjars/**", "/vendors/**").permitAll()
                // 主管專用路徑（新增、刪除管理員）
                .antMatchers("/admin/adminBackend/add", "/admin/adminBackend/delete/**").hasRole("SUPERVISOR")
                // 管理員相關路徑
                .antMatchers("/admin/**").hasAnyRole("ADMIN", "SUPERVISOR")
                // 其他請求需要認證
                .anyRequest().authenticated()
            .and()
            
            // 表單登入配置
            .formLogin()
                .loginPage("/admin/login")
                .loginProcessingUrl("/admin/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(adminAuthenticationSuccessHandler())
                .failureHandler(adminAuthenticationFailureHandler())
                .permitAll()
            .and()
            
            // 登出配置
            .logout()
                .logoutUrl("/admin/logout")
                .logoutSuccessUrl("/admin/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            .and()
            
            // Session 管理
            .sessionManagement()
                .sessionFixation().migrateSession()
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false);
    }

    @Bean
    public AuthenticationSuccessHandler adminAuthenticationSuccessHandler() {
        return (request, response, authentication) -> {
            String email = authentication.getName();
            loginAttemptService.loginSucceeded(email);
            request.getSession().setAttribute("adminEmail", email);
            response.sendRedirect("/admin/adminBackend");
        };
    }

    @Bean
    public AuthenticationFailureHandler adminAuthenticationFailureHandler() {
        return (request, response, exception) -> {
            String email = request.getParameter("email");
            if (email != null) {
                loginAttemptService.loginFailed(email);
                if (loginAttemptService.isBlocked(email)) {
                    long remainingTime = loginAttemptService.getRemainingLockTime(email);
                    request.getSession().setAttribute("error", "帳號已被鎖定，請 " + remainingTime + " 分鐘後再試");
                } else {
                    request.getSession().setAttribute("error", "帳號或密碼錯誤");
                }
            }
            response.sendRedirect("/admin/login?error");
        };
    }
}
