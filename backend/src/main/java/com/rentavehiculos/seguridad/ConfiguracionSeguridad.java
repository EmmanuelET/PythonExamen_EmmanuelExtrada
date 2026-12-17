package com.rentavehiculos.seguridad;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ConfiguracionSeguridad {

    @Bean
    public PasswordEncoder codificadorContrasena() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecretKey claveJwt(
            @Value("${seguridad.jwt.secreto}") String secreto) {

        byte[] bytes = Base64.getDecoder().decode(secreto);

        if (bytes.length < 32) {
            throw new IllegalArgumentException(
                "La clave JWT debe tener al menos 32 bytes"
            );
        }

        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder codificadorJwt(SecretKey claveJwt) {

        return NimbusJwtEncoder
                .withSecretKey(claveJwt)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder decodificadorJwt(SecretKey claveJwt) {

        NimbusJwtDecoder decodificador = NimbusJwtDecoder
                .withSecretKey(claveJwt)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decodificador.setJwtValidator(
            JwtValidators.createDefaultWithIssuer("renta-vehiculos")
        );

        return decodificador;
    }

    @Bean
    public JwtAuthenticationConverter convertidorJwt() {

        JwtGrantedAuthoritiesConverter convertidorRoles =
                new JwtGrantedAuthoritiesConverter();

        convertidorRoles.setAuthoritiesClaimName("rol");
        convertidorRoles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter convertidor =
                new JwtAuthenticationConverter();

        convertidor.setJwtGrantedAuthoritiesConverter(
            convertidorRoles
        );

        return convertidor;
    }

    @Bean
    public SecurityFilterChain cadenaSeguridad(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(sesion ->
                sesion.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(autorizacion ->
                autorizacion

                    .requestMatchers(
                        HttpMethod.POST,
                        "/api/autenticacion/login"
                    ).permitAll()

                    .requestMatchers("/api/**")
                    .hasRole("EMPLOYEE")

                    .anyRequest().denyAll()
            )

            .oauth2ResourceServer(oauth ->
                oauth.jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                        convertidorJwt()
                    )
                )
            )

            .formLogin(formulario -> formulario.disable())

            .httpBasic(basica -> basica.disable());

        return http.build();
    }
}