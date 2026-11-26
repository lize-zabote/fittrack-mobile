package org.udesc.fittrack.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.filter.ShallowEtagHeaderFilter;
import org.udesc.fittrack.repository.UsuarioRepository;
import org.udesc.fittrack.security.AutenticacaoFilter;
import org.udesc.fittrack.security.JwtService;

@Configuration
public class AppConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<AutenticacaoFilter> filtroAutenticacao(JwtService jwt, UsuarioRepository usuarios,
                                                                         ObjectMapper mapper) {
        FilterRegistrationBean<AutenticacaoFilter> reg =
                new FilterRegistrationBean<>(new AutenticacaoFilter(jwt, usuarios, mapper));
        reg.addUrlPatterns("/api/v1/*");
        reg.setOrder(1);
        return reg;
    }

    @Bean
    public FilterRegistrationBean<ShallowEtagHeaderFilter> etagCatalogo() {
        FilterRegistrationBean<ShallowEtagHeaderFilter> reg = new FilterRegistrationBean<>(new ShallowEtagHeaderFilter());
        reg.addUrlPatterns("/api/v1/modalidades", "/api/v1/modalidades/*");
        reg.setOrder(2);
        return reg;
    }
}
