package com.yu.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import com.yu.interceptor.OperationInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfig implements WebMvcConfigurer {
    @Autowired
    private OperationInterceptor operationInterceptor;

    @Value("${file.isOpenNoLoginDownload:false}")
    private boolean isOpenNoLoginDownload;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //登录鉴权分级（TODO 11）：上传需登录，删除仅管理员；
        //浏览/下载默认需登录，置isOpenNoLoginDownload=true后恢复未登录只读
        //仅精确匹配存在映射的接口做校验：无映射路径落到静态资源处理器时无HandlerMethod，
        //此处抛出的异常无法被@ControllerAdvice处理，会导致本应404的请求变成500，故不做全量拦截
        registry.addInterceptor(new SaInterceptor(handle -> {
            if (!isOpenNoLoginDownload) {
                SaRouter.match("/", "/old", "/download", "/preview", "/export", "/downloadAll")
                        .check(r -> StpUtil.checkLogin());
            }
            SaRouter.match("/upload").matchMethod("POST")
                    .check(r -> StpUtil.checkLogin());
            SaRouter.match("/delete", "/delAll").matchMethod("POST")
                    .check(r -> StpUtil.checkRole("admin"));
        })).addPathPatterns("/**")
          //错误页走容器的ERROR分发，不经过sa-token上下文，须在mvc层排除否则SaTokenContext未初始化报500
          .excludePathPatterns("/error");
        registry.addInterceptor(operationInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/", "/favicon.ico", "/error");
    }
}
