package cn.edu.swu.auth;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebFilter(urlPatterns = "/*")  // 拦截所有请求
public class AuthFilter extends HttpFilter
{
    // 不需要登录的路径
    private static final String[] EXCLUDE_PATHS = {
            "/login.html",
            "/login",
            "/logout",
            "/css/",
            "/captcha",
            "/register.html",
            "/register",
            "/js/",
            "/index.html",
            "/images/",
            "/",
            "/bookstore",
            "/bookstore/"
    };
    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException
    {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.substring(contextPath.length());

        System.out.println("拦截请求: " + path);

        // 检查是否是排除路径
        if (isExcludePath(path)) {
            System.out.println("放行路径: " + path);
            chain.doFilter(request, response);
            return;  // 必须 return，否则会继续执行下面的代码
        }

        HttpSession session = request.getSession(false);
        if (session != null)
        {
            String loginToken = (String) session.getAttribute(LoginServlet.LOGIN_TOKEN_KEY);

            if (LoginServlet.LOGIN_TOKEN_VALUE.equals(loginToken))
            {
                System.out.println("用户已登录，放行");
                chain.doFilter(request, response);
                return;
            }
            else
            {
                System.out.println("用户未登录，跳转登录页");
                response.sendRedirect(contextPath + "/login.html");
                return;
            }
        }

        // 未登录或 session 为 null，重定向到登录页
        System.out.println("用户未登录，跳转登录页");
        response.sendRedirect(contextPath + "/login.html");
    }

    private boolean isExcludePath(String path)
    {
        for (String excludePath : EXCLUDE_PATHS)
        {
            if (path.equals(excludePath) || path.startsWith(excludePath))
            {
                return true;
            }
        }
        return false;
    }
}