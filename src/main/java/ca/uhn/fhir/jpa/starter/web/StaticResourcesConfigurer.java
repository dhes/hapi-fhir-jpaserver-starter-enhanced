package ca.uhn.fhir.jpa.starter.web;

import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourcesConfigurer implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(@NotNull ResourceHandlerRegistry registry) {
        // Serve CQL Runner specifically from classpath:/static/static/
        if (!registry.hasMappingForPattern("/cql-runner/**")) {
            registry
                .addResourceHandler("/cql-runner/**")
                .addResourceLocations("classpath:/static/static/");
        }
    }

    @Override
    public void addViewControllers(@NotNull ViewControllerRegistry registry) {
        // Redirect /cql-runner/ to /cql-runner/index.html
        registry.addViewController("/cql-runner/").setViewName("forward:/cql-runner/index.html");
    }
}