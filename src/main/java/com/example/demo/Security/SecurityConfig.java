package com.example.demo.Security;

import com.example.demo.Service.CustomOauthHander;
import com.example.demo.Service.JwtAuthFilter;
import com.example.demo.Service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenBasedRememberMeServices;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;

import javax.sql.DataSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // private final CustomOAuth2SuccessHandler successHandler;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private JwtAuthFilter jwtAuthFilter;
    @Autowired
    private CustomOauthHander successHander;

    @Bean
    public PersistentTokenRepository persistentTokenRepository(DataSource dataSource) {
        JdbcTokenRepositoryImpl repo = new JdbcTokenRepositoryImpl();
        repo.setDataSource(dataSource);
        repo.setCreateTableOnStartup(false);//create table automatically persistent-login table
        return repo;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, PersistentTokenRepository tokenRepo) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests((authorize) -> authorize
                        .requestMatchers("/auth/login", "/auth/**", "/oauth2/**").permitAll()

                        // Teacher/Admin controller
                        .requestMatchers("/main/headDpt").hasRole("ADMIN")
                        .requestMatchers("/main/teacher/profile").hasAnyRole("ADMIN", "TEACHER")
                        .requestMatchers("/main/teacher/update/**").hasRole("ADMIN")
                        .requestMatchers("/main/head/update/**").hasRole("ADMIN")
                        .requestMatchers("/main/teacher/delete/**").hasRole("ADMIN")
                        .requestMatchers("/main/head/delete/**").hasRole("ADMIN")

                        // Student controller
                        .requestMatchers("/student/view/**").hasAnyRole("STUDENT", "ADMIN")
                        .requestMatchers("/student/update/**").hasAnyRole("ADMIN", "TEACHER")
                        .requestMatchers("/student/delete/**").hasRole("ADMIN")

                        // Auth extras
                        .requestMatchers("/auth/me").authenticated()
                        .requestMatchers("/auth/change/password").authenticated()

                        .anyRequest().authenticated()
                )
                .formLogin(AbstractHttpConfigurer::disable) // disable default login page
                .httpBasic(Customizer.withDefaults())
//                .sessionManagement(session -> session
//                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
//                )

                .sessionManagement((session) -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .rememberMe((remember) -> remember
                        .key("mysuper-secret-rememberme-key-2025")
                        .tokenRepository(tokenRepo)
                        .userDetailsService(userDetailsService)
                        .rememberMeParameter("rememberMe")   // frontend form/JSON field name
                        .tokenValiditySeconds(60 * 60 * 24 * 14)
                )
                .oauth2Login(oath -> oath
                        .loginPage("/login")
                        .successHandler(successHander)
                );
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);


        return http.build();
    }

    @Bean
    public RememberMeServices rememberMeServices(PersistentTokenRepository tokenRepo) {
        var svc = new PersistentTokenBasedRememberMeServices(
                "mysuper-secret-rememberme-key-2025", // same key as in rememberMe() config
                userDetailsService,
                tokenRepo
        );
        svc.setAlwaysRemember(false); // only when client asks
        svc.setTokenValiditySeconds(60 * 60 * 24 * 14);
        return svc;
    }


    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
