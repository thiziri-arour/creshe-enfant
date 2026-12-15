package com.demo.springJwt.config;


import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.demo.springJwt.filter.JwtAuthenticationFilter;
import com.demo.springJwt.service.UserDetailsServiceImp;

@Configuration
@EnableWebSecurity
public class SecurityConfig implements WebMvcConfigurer {

    private static final String[] PERSONNEL = {"EDUCATEUR", "ADMIN"};

    private final UserDetailsServiceImp userDetailsServiceImp;

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private final CustomLogoutHandler logoutHandler;

    public SecurityConfig(UserDetailsServiceImp userDetailsServiceImp,
                          JwtAuthenticationFilter jwtAuthenticationFilter,
                          CustomLogoutHandler logoutHandler) {
        this.userDetailsServiceImp = userDetailsServiceImp;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.logoutHandler = logoutHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(configurationSource()))
                .authorizeHttpRequests(
                        req->req
                                // Inscriptions d'un enfant : le parent pour ses enfants, ou le personnel
                                // (avant la lecture publique des activités et événements)
                                .requestMatchers("/activites/*/inscriptions/**", "/evenements/*/inscriptions/**").authenticated()

                                // --- Public ---
                                .requestMatchers("/login", "/error").permitAll()
                                .requestMatchers(HttpMethod.POST, "/preins/add", "/contact").permitAll()
                                .requestMatchers(HttpMethod.GET, "/activites/**", "/evenements/**", "/newsletters/**",
                                        "/programmes/**", "/educateurs/**", "/site/**").permitAll()

                                // --- Administration ---
                                .requestMatchers("/users/**", "/admin/**", "/preins/**", "/educateurs/**", "/site/**", "/contact/**")
                                        .hasAuthority("ADMIN")

                                // --- Pointages ---
                                .requestMatchers(HttpMethod.POST, "/pointages").hasAnyAuthority(PERSONNEL)
                                .requestMatchers("/pointages/aujourdhui", "/pointages/qrcode/**").hasAnyAuthority(PERSONNEL)
                                .requestMatchers("/pointages/**").authenticated()

                                // --- Absences (contrôle parent / personnel dans le service) ---
                                .requestMatchers("/absences/aujourdhui").hasAnyAuthority(PERSONNEL)
                                .requestMatchers(HttpMethod.GET, "/absences").hasAnyAuthority(PERSONNEL)
                                .requestMatchers(HttpMethod.PUT, "/absences/**").hasAnyAuthority(PERSONNEL)
                                .requestMatchers("/absences/**").authenticated()

                                // --- Enfants et parents ---
                                .requestMatchers("/enfants/parent/**").authenticated()
                                .requestMatchers("/enfants/**", "/parents/**").hasAnyAuthority(PERSONNEL)

                                // --- Contenus gérés par le personnel ---
                                .requestMatchers("/activites/**", "/evenements/**", "/newsletters/**", "/programmes/**",
                                        "/inscriptionsA/**", "/inscriptionsE/**", "/examens/**", "/badges/**", "/profils/**",
                                        "/qr/**").hasAnyAuthority(PERSONNEL)

                                .anyRequest().authenticated()
                ).userDetailsService(userDetailsServiceImp)
                .sessionManagement(session->session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                        
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(
                        e->e.accessDeniedHandler(
                                        (request, response, accessDeniedException)->response.setStatus(403)
                                )
                                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .logout(l->l
                        .logoutUrl("/logout")
                        .addLogoutHandler(logoutHandler)
                        .logoutSuccessHandler((request, response, authentication) -> SecurityContextHolder.clearContext()
                        ))
                .build();

    }




    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }


@Bean
    public CorsConfigurationSource configurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
                    configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
                    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));
                    configuration.setAllowedHeaders(Arrays.asList("Content-Type", "Authorization"));
                    configuration.setAllowCredentials(true);
     
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}


