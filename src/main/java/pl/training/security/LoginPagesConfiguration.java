package pl.training.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class LoginPagesConfiguration implements WebMvcConfigurer {

    @Override
    public void addViewControllers(final ViewControllerRegistry registry) {
        registry.addViewController("login.html").setViewName("login-form");
        registry.addViewController("index.html").setViewName("index");
        registry.addViewController("/").setViewName("index");
    }

}
