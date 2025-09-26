package example.gradtest;

import example.gradtest.Interceptor.GuideInterceptor;
import example.gradtest.Interceptor.LoginInterceptor;
import example.gradtest.Interceptor.TravelerInterceptor;
import example.gradtest.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final UserRepository userRepository;

    // ✅ CORS 설정
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:3000", "http://localhost:5173")
                .allowedMethods("GET","POST","PUT","PATCH","DELETE","OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    // ✅ 인터셉터 설정
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 로그인 인터셉터
        registry.addInterceptor(new LoginInterceptor())
                .order(1)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 로그인/회원가입 관련
                        "/user/login", "/user/login/**",
                        "/user/save-guide", "/user/save-traveler",
                        "/user/api/session/logout",   // ✅ 로그아웃 예외 추가
                        "/user/**",

                        // API & 오류 & 정적 리소스
                        "/api/**",
                        "/error", "/error-page/**",
                        "/css/**", "/js/**", "/images/**", "/uploads/**",
                        "/favicon.ico", "/**/*.png", "/**/*.jpg", "/**/*.jpeg",
                        "/**/*.svg", "/**/*.webp", "/**/*.css", "/**/*.js"
                );

        // 여행자 전용 보호 경로
        registry.addInterceptor(new TravelerInterceptor(userRepository))
                .order(2)
                .addPathPatterns("/notice/save");

        // 가이드 전용 보호 경로
        registry.addInterceptor(new GuideInterceptor(userRepository))
                .order(2)
                .addPathPatterns("/guide/**");
    }

    // ✅ 정적 리소스 핸들러
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:src/main/resources/static/uploads/");
    }
}