package kh.carbonvision.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import kh.carbonvision.common.interceptor.CheckAdminInterceptor;
import kh.carbonvision.common.interceptor.CheckLoginInterceptor;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
	
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new CheckLoginInterceptor())
				.addPathPatterns("/member/myPage","/member/withdraw","/member/info","/member/point","/member/community","/member/season");
		registry.addInterceptor(new CheckAdminInterceptor())
        .addPathPatterns("/admin/**");
	}
	
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/profile-img/**")
				.addResourceLocations("file:///c:/profiles/","classpath:/static/images/");
	}
}
