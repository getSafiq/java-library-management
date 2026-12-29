package com.safiq.library.config;

import com.safiq.library.domain.Member;
import com.safiq.library.repository.MemberRepository;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(
            auth ->
                auth.requestMatchers(
                        "/", "/books", "/login", "/css/**", "/actuator/health", "/api/v1/books")
                    .permitAll()
                    .requestMatchers("/admin/**")
                    .hasAnyRole("LIBRARIAN", "ADMIN")
                    .anyRequest()
                    .authenticated())
        .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/books", true).permitAll())
        .logout(logout -> logout.logoutSuccessUrl("/books").permitAll())
        .build();
  }

  @Bean
  public UserDetailsService userDetailsService(MemberRepository memberRepository) {
    return username -> {
      Member m =
          memberRepository
              .findByUsername(username.toLowerCase())
              .orElseThrow(() -> new UsernameNotFoundException("Unknown user: " + username));
      return new User(
          m.getUsername(),
          m.getPasswordHash(),
          List.of(new SimpleGrantedAuthority("ROLE_" + m.getRole().name())));
    };
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
