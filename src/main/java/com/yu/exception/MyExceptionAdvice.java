package com.yu.exception;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 自定义容器错误页；实现ErrorController以抑制BasicErrorController注册，避免/error映射冲突
 */
@Controller
public class MyExceptionAdvice implements ErrorController {

    @RequestMapping("/error")
    public String error() {
        return "404";
    }
}
