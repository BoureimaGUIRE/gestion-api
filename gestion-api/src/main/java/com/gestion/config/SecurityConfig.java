package com.gestion.config;

import com.gestion.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/pre-login").permitAll()
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/dashboard").hasAuthority("DASHBOARD_READ")
                        .requestMatchers(HttpMethod.GET, "/api/reports/**").hasAuthority("REPORT_READ")
                        .requestMatchers(HttpMethod.GET, "/api/agents/**").hasAuthority("AGENT_READ")
                        .requestMatchers(HttpMethod.POST, "/api/agents/**").hasAuthority("AGENT_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/agents/**").hasAuthority("AGENT_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/agents/**").hasAuthority("AGENT_DELETE")
                        .requestMatchers(HttpMethod.GET, "/api/roles/**").hasAuthority("ROLE_READ")
                        .requestMatchers(HttpMethod.POST, "/api/roles/**").hasAuthority("ROLE_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/roles/**").hasAuthority("ROLE_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/roles/**").hasAuthority("ROLE_DELETE")
                        .requestMatchers(HttpMethod.GET, "/api/permissions/**").hasAuthority("PERMISSION_READ")
                        .requestMatchers(HttpMethod.POST, "/api/permissions/**").hasAuthority("PERMISSION_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/permissions/**").hasAuthority("PERMISSION_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/permissions/**").hasAuthority("PERMISSION_DELETE")
                        .requestMatchers(HttpMethod.GET, "/api/succursales/**").hasAuthority("SUCCURSALE_READ")
                        .requestMatchers(HttpMethod.POST, "/api/succursales/**").hasAuthority("SUCCURSALE_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/succursales/**").hasAuthority("SUCCURSALE_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/succursales/**").hasAuthority("SUCCURSALE_DELETE")
                        .requestMatchers(HttpMethod.GET, "/api/articles/**").hasAuthority("ARTICLE_READ")
                        .requestMatchers(HttpMethod.POST, "/api/articles/**").hasAuthority("ARTICLE_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/articles/**").hasAuthority("ARTICLE_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/articles/**").hasAuthority("ARTICLE_DELETE")
                        .requestMatchers(HttpMethod.GET, "/api/unites-mesure/**").hasAuthority("ARTICLE_READ")
                        .requestMatchers(HttpMethod.GET, "/api/categories/**").hasAuthority("CATEGORIE_READ")
                        .requestMatchers(HttpMethod.POST, "/api/categories/**").hasAuthority("CATEGORIE_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/categories/**").hasAuthority("CATEGORIE_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/categories/**").hasAuthority("CATEGORIE_DELETE")
                        .requestMatchers(HttpMethod.GET, "/api/stocks/articles-disponibles").hasAnyAuthority("STOCK_READ", "STOCK_UPDATE")
                        .requestMatchers(HttpMethod.GET, "/api/stocks/**").hasAuthority("STOCK_READ")
                        .requestMatchers(HttpMethod.PUT, "/api/stocks/**").hasAuthority("STOCK_UPDATE")
                        .requestMatchers(HttpMethod.POST, "/api/stocks/**").hasAuthority("STOCK_UPDATE")
                        .requestMatchers(HttpMethod.GET, "/api/inventaires/**").hasAuthority("INVENTAIRE_READ")
                        .requestMatchers(HttpMethod.POST, "/api/inventaires/**").hasAuthority("INVENTAIRE_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/inventaires/*/validate").hasAuthority("INVENTAIRE_VALIDATE")
                        .requestMatchers(HttpMethod.PUT, "/api/inventaires/*/apply-ecarts").hasAuthority("INVENTAIRE_APPLY_ECARTS")
                        .requestMatchers(HttpMethod.PUT, "/api/inventaires/**").hasAuthority("INVENTAIRE_UPDATE")
                        .requestMatchers(HttpMethod.GET, "/api/inventaire-corrections/**").hasAuthority("INVENTAIRE_READ")
                        .requestMatchers(HttpMethod.POST, "/api/inventaire-corrections/**").hasAuthority("INVENTAIRE_UPDATE")
                        .requestMatchers(HttpMethod.PUT, "/api/inventaire-corrections/*/valider").hasAnyAuthority("INVENTAIRE_VALIDATE", "INVENTAIRE_APPLY_ECARTS")
                        .requestMatchers(HttpMethod.PUT, "/api/inventaire-corrections/*/rejeter").hasAuthority("INVENTAIRE_VALIDATE")
                        .requestMatchers(HttpMethod.GET, "/api/prix/**").hasAuthority("PRIX_READ")
                        .requestMatchers(HttpMethod.POST, "/api/prix/**").hasAuthority("PRIX_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/prix/**").hasAuthority("PRIX_UPDATE")
                        .requestMatchers(HttpMethod.GET, "/api/transferts/**").hasAuthority("TRANSFERT_READ")
                        .requestMatchers(HttpMethod.POST, "/api/transferts/*/validate").hasAuthority("TRANSFERT_VALIDATE")
                        .requestMatchers(HttpMethod.POST, "/api/transferts/*/cancel").hasAuthority("TRANSFERT_CANCEL")
                        .requestMatchers(HttpMethod.POST, "/api/transferts/**").hasAuthority("TRANSFERT_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/transferts/**").hasAuthority("TRANSFERT_CREATE")
                        .requestMatchers(HttpMethod.GET, "/api/partenaires/**").hasAuthority("PARTENAIRE_READ")
                        .requestMatchers(HttpMethod.POST, "/api/partenaires/**").hasAuthority("PARTENAIRE_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/partenaires/**").hasAuthority("PARTENAIRE_UPDATE")
                        .requestMatchers(HttpMethod.DELETE, "/api/partenaires/**").hasAuthority("PARTENAIRE_DELETE")
                        .requestMatchers(HttpMethod.GET, "/api/ventes/**").hasAuthority("VENTE_READ")
                        .requestMatchers(HttpMethod.POST, "/api/ventes/*/validate").hasAuthority("VENTE_VALIDATE")
                        .requestMatchers(HttpMethod.POST, "/api/ventes/*/cancel").hasAuthority("VENTE_CANCEL")
                        .requestMatchers(HttpMethod.POST, "/api/ventes/**").hasAuthority("VENTE_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/ventes/**").hasAuthority("VENTE_CREATE")
                        .requestMatchers(HttpMethod.GET, "/api/achats/**").hasAuthority("ACHAT_READ")
                        .requestMatchers(HttpMethod.POST, "/api/achats/*/validate").hasAuthority("ACHAT_VALIDATE")
                        .requestMatchers(HttpMethod.POST, "/api/achats/*/cancel").hasAuthority("ACHAT_CANCEL")
                        .requestMatchers(HttpMethod.POST, "/api/achats/**").hasAuthority("ACHAT_CREATE")
                        .requestMatchers(HttpMethod.PUT, "/api/achats/**").hasAuthority("ACHAT_CREATE")
                        .requestMatchers(HttpMethod.GET, "/api/reglements/**").hasAuthority("REGLEMENT_READ")
                        .requestMatchers(HttpMethod.POST, "/api/reglements/**").hasAuthority("REGLEMENT_CREATE")
                        .requestMatchers(HttpMethod.GET, "/api/journal-activite", "/api/journal-activite/**").hasAuthority("JOURNAL_READ")
                        .requestMatchers(HttpMethod.GET, "/api/journal/**").hasAuthority("JOURNAL_READ")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
