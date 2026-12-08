package itu.org.gestionstock.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import itu.org.gestionstock.service.auth.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

        private final CustomUserDetailsService userDetailsService;
        private final CustomAuthenticationSuccessHandler authenticationSuccessHandler;

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationProvider authenticationProvider() {
                DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
                authProvider.setPasswordEncoder(passwordEncoder());
                return authProvider;
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests(auth -> auth
                                                // Ressources publiques
                                                .requestMatchers("/assets/**", "/css/**", "/js/**", "/img/**",
                                                                "/fonts/**", "/webjars/**")
                                                .permitAll()
                                                .requestMatchers("/login", "/error", "/api/public/**").permitAll()

                                                // Administration - Niveau 5 (Admin, DG)
                                                .requestMatchers("/admin/**").hasAnyRole("ADMIN", "DIRECTEUR_GENERAL")
                                                .requestMatchers("/admin/utilisateurs/**").hasRole("ADMIN")
                                                .requestMatchers("/admin/roles/**").hasRole("ADMIN")

                                                // Achats - Niveau 2+ (Acheteurs, Responsables, Directeurs)
                                                .requestMatchers("/achats/validation/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_ACHATS", "RESP_ACHAT")
                                                .requestMatchers("/achats/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_ACHATS", "RESP_ACHAT", "ACHETEUR")
                                                .requestMatchers("/fournisseurs/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_ACHATS", "RESP_ACHAT", "ACHETEUR")
                                                .requestMatchers("/commandes-fournisseur/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_ACHATS", "RESP_ACHAT", "ACHETEUR")
                                                .requestMatchers("/factures-fournisseur/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_ACHATS", "DIRECTEUR_FINANCIER",
                                                                "CHEF_COMPTABLE", "COMPTABLE")

                                                // Ventes - Niveau 2+ (Commerciaux, Responsables, Directeurs)
                                                .requestMatchers("/ventes/validation/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_VENTES", "RESP_COMMERCIAL")
                                                .requestMatchers("/ventes/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_VENTES", "RESP_COMMERCIAL",
                                                                "COMMERCIAL")
                                                .requestMatchers("/clients/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_VENTES", "RESP_COMMERCIAL",
                                                                "COMMERCIAL")
                                                .requestMatchers("/commandes-client/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_VENTES", "RESP_COMMERCIAL",
                                                                "COMMERCIAL")
                                                .requestMatchers("/devis/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_VENTES", "RESP_COMMERCIAL",
                                                                "COMMERCIAL")
                                                .requestMatchers("/factures-client/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_VENTES", "DIRECTEUR_FINANCIER",
                                                                "CHEF_COMPTABLE", "COMPTABLE")

                                                // Logistique et Stock - Niveau 2+ (Magasiniers, Préparateurs,
                                                // Responsables)
                                                .requestMatchers("/stock/ajustements/validation/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_LOGISTIQUE", "RESP_STOCK")
                                                .requestMatchers("/stock/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_LOGISTIQUE", "RESP_STOCK", "RESP_DEPOT",
                                                                "MAGASINIER",
                                                                "PREPARATEUR")
                                                .requestMatchers("/depots/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_LOGISTIQUE", "RESP_STOCK", "RESP_DEPOT")
                                                .requestMatchers("/mouvements-stock/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_LOGISTIQUE", "RESP_STOCK", "RESP_DEPOT",
                                                                "MAGASINIER")
                                                .requestMatchers("/inventaire/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_LOGISTIQUE", "RESP_STOCK", "RESP_DEPOT",
                                                                "MAGASINIER")
                                                .requestMatchers("/livraisons/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_LOGISTIQUE", "RESP_DEPOT", "MAGASINIER",
                                                                "PREPARATEUR")
                                                .requestMatchers("/receptions/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_LOGISTIQUE", "RESP_DEPOT", "MAGASINIER")

                                                // Articles - Lecture pour plusieurs rôles
                                                .requestMatchers("/articles/edit/**", "/articles/new",
                                                                "/articles/delete/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_ACHATS", "RESP_ACHAT")
                                                .requestMatchers("/articles/**").hasAnyRole(
                                                                "ADMIN", "DIRECTEUR_GENERAL", "DIRECTEUR_ACHATS",
                                                                "DIRECTEUR_VENTES",
                                                                "DIRECTEUR_LOGISTIQUE",
                                                                "RESP_STOCK", "RESP_DEPOT", "RESP_ACHAT",
                                                                "RESP_COMMERCIAL",
                                                                "ACHETEUR", "COMMERCIAL", "MAGASINIER", "PREPARATEUR",
                                                                "CONSULTANT", "AUDITEUR")

                                                // Finance et Trésorerie
                                                .requestMatchers("/tresorerie/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_FINANCIER", "CHEF_COMPTABLE",
                                                                "COMPTABLE")
                                                .requestMatchers("/caisses/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_FINANCIER", "CHEF_COMPTABLE",
                                                                "COMPTABLE")
                                                .requestMatchers("/paiements/**")
                                                .hasAnyRole("ADMIN", "DIRECTEUR_FINANCIER", "CHEF_COMPTABLE",
                                                                "COMPTABLE")

                                                // KPIs et Rapports
                                                .requestMatchers("/kpi/**", "/rapports/**", "/dashboard/**").hasAnyRole(
                                                                "ADMIN", "DIRECTEUR_GENERAL", "DIRECTEUR_ACHATS",
                                                                "DIRECTEUR_VENTES",
                                                                "DIRECTEUR_LOGISTIQUE", "DIRECTEUR_FINANCIER",
                                                                "AUDITEUR")

                                                // Audit - Uniquement Admin et Auditeur
                                                .requestMatchers("/audit/**").hasAnyRole("ADMIN", "AUDITEUR")

                                                // Tout le reste nécessite une authentification
                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login")
                                                .successHandler(authenticationSuccessHandler)
                                                .failureUrl("/login?error=true")
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/login?logout=true")
                                                .invalidateHttpSession(true)
                                                .deleteCookies("JSESSIONID")
                                                .permitAll())
                                .exceptionHandling(ex -> ex
                                                .accessDeniedPage("/error/403"))
                                .sessionManagement(session -> session
                                                .maximumSessions(1)
                                                .expiredUrl("/login?expired=true"))
                                .rememberMe(remember -> remember
                                                .key("gestionstock-remember-me-key")
                                                .tokenValiditySeconds(86400) // 24 heures
                                                .userDetailsService(userDetailsService));

                return http.build();
        }
}
