package com.smartatm.security;

import jakarta.servlet.DispatcherType;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configures dual Spring Security filter chains: 1) Stateless JWT chain for
 * /api/** REST endpoints (Postman / API clients) 2) Session-based formLogin +
 * CSRF chain for JSP views (all main pages require login)
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final RoleBasedAuthenticationSuccessHandler successHandler;

    public SecurityConfig(RoleBasedAuthenticationSuccessHandler successHandler) {
        this.successHandler = successHandler;
    }

<<<<<<< HEAD
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public JwtUtil jwtUtil(@Value("${smartatm.jwt.secret}") String secret,
            @Value("${smartatm.jwt.expiration-ms:86400000}") long expirationMs) {
        return new JwtUtil(secret, expirationMs);
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil,
            CustomUserDetailsService customUserDetailsService) {
        return new JwtAuthenticationFilter(jwtUtil, customUserDetailsService);
    }

    /**
     * Stateless JWT security chain for /api/** REST endpoints.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http.securityMatcher("/api/**").csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth.requestMatchers("/api/auth/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/atms", "/api/atms/**").authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/atms/**").hasAnyRole("OPS_ADMIN", "SYS_ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/atms/**").hasAnyRole("OPS_ADMIN", "SYS_ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/atms/**").hasAnyRole("OPS_ADMIN", "SYS_ADMIN")

                        .anyRequest().authenticated())

                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Session-based Spring MVC / JSP security chain. Main application pages (/,
     * /atms/**, /issues/**, /admin/**, /sysadmin/**) require login.
     */
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth.dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR)
                .permitAll()
                .requestMatchers("/login", "/register", "/access-denied", "/css/**", "/js/**", "/images/**", "/about",
                        "/contact")
                .permitAll()
                // Public ATM search and locator
                .requestMatchers(HttpMethod.GET, "/", "/atms/search", "/atms/**").permitAll()

                .requestMatchers("/issues/**").hasRole("CUSTOMER").requestMatchers("/admin/**")
                .hasAnyRole("OPS_ADMIN", "SYS_ADMIN").requestMatchers("/sysadmin/**").hasRole("SYS_ADMIN").anyRequest()
                .authenticated())
                .formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login").usernameParameter("email")
                        .passwordParameter("password").successHandler(successHandler)

                        .failureUrl("/login?error=true").permitAll())
                .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));

        return http.build();
    }
=======
	public SecurityConfig(RoleBasedAuthenticationSuccessHandler successHandler) {
		this.successHandler = successHandler;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
		return authConfig.getAuthenticationManager();
	}

	@Bean
	public JwtUtil jwtUtil(@Value("${smartatm.jwt.secret}") String secret,
			@Value("${smartatm.jwt.expiration-ms:86400000}") long expirationMs) {
		return new JwtUtil(secret, expirationMs);
	}

	@Bean
	public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil,
			CustomUserDetailsService customUserDetailsService) {
		return new JwtAuthenticationFilter(jwtUtil, customUserDetailsService);
	}

	/**
	 * Stateless JWT security chain for /api/** REST endpoints.
	 */
	@Bean
	@Order(1)
	public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http,
			JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
		http.securityMatcher("/api/**").csrf(csrf -> csrf.disable())
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				.authorizeHttpRequests(auth -> auth.requestMatchers("/api/auth/**").permitAll()

						.requestMatchers(HttpMethod.GET, "/api/atms", "/api/atms/**").authenticated()

						.requestMatchers(HttpMethod.POST, "/api/atms/**").hasAnyRole("OPS_ADMIN", "SYS_ADMIN")


						.requestMatchers(HttpMethod.PATCH, "/api/atms/**").hasAnyRole("OPS_ADMIN", "SYS_ADMIN")

						.requestMatchers(HttpMethod.DELETE, "/api/atms/**").hasAnyRole("OPS_ADMIN", "SYS_ADMIN")

						.anyRequest().authenticated())

				.exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	/**
	 * Session-based Spring MVC / JSP security chain. Main application pages (/,
	 * /atms/**, /issues/**, /admin/**, /sysadmin/**) require login.
	 */
	@Bean
	@Order(2)
	public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {

		http.authorizeHttpRequests(auth -> auth.dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR)
				.permitAll().requestMatchers("/login", "/register", "/access-denied", "/css/**", "/js/**", "/images/**")
				.permitAll()
				// Public ATM search and locator
				.requestMatchers(HttpMethod.GET, "/", "/atms/search", "/atms/**").permitAll()

				.requestMatchers("/issues/**").hasRole("CUSTOMER").requestMatchers("/admin/**")
				.hasAnyRole("OPS_ADMIN", "SYS_ADMIN").requestMatchers("/sysadmin/**").hasRole("SYS_ADMIN").anyRequest()
				.authenticated())
				.formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login").usernameParameter("email")
						.passwordParameter("password").successHandler(successHandler)

						.failureUrl("/login?error=true").permitAll())
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout=true")
						.invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
				.exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));

		return http.build();
	}
>>>>>>> origin/vaish
}