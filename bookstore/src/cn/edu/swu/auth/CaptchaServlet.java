package cn.edu.swu.auth;

import cn.edu.swu.util.CaptchaUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(urlPatterns = "/captcha")
public class CaptchaServlet extends HttpServlet
{
    public static final String CAPTCHA_KEY = "CAPTCHA_CODE";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException
    {
        // 生成验证码文本
        String code = CaptchaUtil.generateCode();

        // 将验证码保存到 Session 中
        HttpSession session = req.getSession(true);
        session.setAttribute(CAPTCHA_KEY, code);

        System.out.println("生成验证码：" + code);  // 调试用

        // 设置响应类型为图片
        resp.setContentType("image/jpeg");
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        // 生成验证码图片并输出
        CaptchaUtil.generateImage(code, resp.getOutputStream());
    }
}
