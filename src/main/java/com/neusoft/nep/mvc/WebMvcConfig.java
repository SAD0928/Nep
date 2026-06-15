package com.neusoft.nep.mvc;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/", "/css/");
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/", "/js/");
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/", "/images/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("index");
        registry.addViewController("/index.html").setViewName("index");
        registry.addViewController("/neps/login").setViewName("neps/login");
        registry.addViewController("/neps/login.html").setViewName("neps/login");
        registry.addViewController("/neps/register").setViewName("neps/register");
        registry.addViewController("/neps/register.html").setViewName("neps/register");
        registry.addViewController("/neps/index").setViewName("neps/index");
        registry.addViewController("/neps/index.html").setViewName("neps/index");
        registry.addViewController("/neps/history").setViewName("neps/history");
        registry.addViewController("/neps/history.html").setViewName("neps/history");
        registry.addViewController("/neps/grid").setViewName("neps/grid");
        registry.addViewController("/neps/grid.html").setViewName("neps/grid");
        registry.addViewController("/nepg/login").setViewName("nepg/login");
        registry.addViewController("/nepg/login.html").setViewName("nepg/login");
        registry.addViewController("/nepg/index").setViewName("nepg/index");
        registry.addViewController("/nepg/index.html").setViewName("nepg/index");
        registry.addViewController("/nepg/entry.html").setViewName("nepg/entry");
        registry.addViewController("/nepg/confirm.html").setViewName("nepg/confirm");
        registry.addViewController("/nepm/login").setViewName("nepm/login");
        registry.addViewController("/nepm/login.html").setViewName("nepm/login");
        registry.addViewController("/nepm/index").setViewName("nepm/index");
        registry.addViewController("/nepm/index.html").setViewName("nepm/index");
        registry.addViewController("/nepm/decision.html").setViewName("nepm/decision");
        registry.addViewController("/nepm/roles.html").setViewName("nepm/roles");
        registry.addViewController("/nepm/users.html").setViewName("nepm/users");
        registry.addViewController("/nepv/index").setViewName("nepv/index");
        registry.addViewController("/nepv/index.html").setViewName("nepv/index");
        registry.addViewController("/nepv/dashboard").setViewName("nepv/dashboard");
        registry.addViewController("/nepv/dashboard.html").setViewName("nepv/dashboard");
        registry.addViewController("/nepv/decision").setViewName("nepv/decision");
        registry.addViewController("/nepv/decision.html").setViewName("nepv/decision");
    }
}
