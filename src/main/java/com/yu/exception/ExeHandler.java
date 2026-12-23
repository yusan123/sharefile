package com.yu.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotRoleException;
import com.yu.util.RequestUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@ControllerAdvice
public class ExeHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExeHandler.class);

    /**
     * 未登录：引导到登录页
     */
    @ExceptionHandler(NotLoginException.class)
    public String notLoginHandler() {
        return "redirect:/login";
    }

    /**
     * 无角色权限：管理员专属操作
     */
    @ExceptionHandler(NotRoleException.class)
    public String notRoleHandler(HttpServletRequest request, Model model,
                                 HttpServletResponse response) {
        response.setStatus(403);
        model.addAttribute("errMsg", "无操作权限，请使用管理员账号");
        LOGGER.info("无权限:来自:{},请求url:{}",
                RequestUtil.getUserInfo(request), request.getRequestURL());
        return "error";
    }

    /**
     * 业务异常：文案面向用户，可安全回显
     */
    @ExceptionHandler(ShareFileException.class)
    public String bizHandler(HttpServletRequest request, ShareFileException e, Model model,
                             HttpServletResponse response) {
        response.setStatus(500);
        model.addAttribute("errMsg", e.getMessage());
        LOGGER.error("出错:来自:{},请求url:{},参数:{},错误信息:{}",
                RequestUtil.getUserInfo(request), request.getRequestURL(),
                RequestUtil.getDecodeQueryString(request), e.getMessage());
        return "error";
    }

    /**
     * 系统异常：固定文案不向用户回显内部信息，完整堆栈只进日志
     */
    @ExceptionHandler(Exception.class)
    public String sysHandler(HttpServletRequest request, Exception e, Model model,
                             HttpServletResponse response) {
        // 框架的405保持原状态码，删除接口POST化后GET请求应为405而非500
        if (e instanceof HttpRequestMethodNotSupportedException) {
            response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            model.addAttribute("errMsg", "请求方式不支持");
        } else {
            response.setStatus(500);
            model.addAttribute("errMsg", "系统繁忙，请稍后再试或联系管理员");
        }
        LOGGER.error("出错:来自:{},请求url:{},参数:{}",
                RequestUtil.getUserInfo(request), request.getRequestURL(),
                RequestUtil.getDecodeQueryString(request), e);
        return "error";
    }
}
