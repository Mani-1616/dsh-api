package com.dsh.api.config;

import com.dsh.api.filter.UserAuthFilter;
import com.dsh.api.repository.UserEntityRepository;
import com.dsh.api.service.UserPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebConfig {

    @Bean
    public FilterRegistrationBean<UserAuthFilter> userAuthenticationFilter(@Autowired UserEntityRepository userEntityRepository, @Autowired UserPermissionService userPermissionService) {
        FilterRegistrationBean<UserAuthFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new UserAuthFilter(userEntityRepository, userPermissionService));
        registrationBean.addUrlPatterns("/api/*");
        registrationBean.setOrder(1);
        return registrationBean;
    }
}
