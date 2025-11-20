package cn.edu.swu.auth;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(urlPatterns = "/logout")  // ✅ 必须添加注解
public class LogOutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {  // ✅ 必须抛出异常

        System.out.println("========== LogOutServlet ==========");

        // ✅ 使用 getSession(false)，避免创建新 session
        HttpSession session = req.getSession(false);

        if (session != null) {
            System.out.println("销毁 Session: " + session.getId());
            session.invalidate();  // 销毁 session
            System.out.println("✅ 登出成功");
        } else {
            System.out.println("⚠️ Session 不存在");
        }

        System.out.println("===================================");

        // ✅ 使用正确的重定向路径
        resp.sendRedirect("./login.html");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // POST 请求也调用 doGet
        doGet(req, resp);
    }
}
