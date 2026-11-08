package shopapi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import shopapi.interceptor.AuthorizedInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthorizedInterceptor authorizedInterceptor;

    public WebConfig(AuthorizedInterceptor authorizedInterceptor) {
        this.authorizedInterceptor = authorizedInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authorizedInterceptor);
    }
}