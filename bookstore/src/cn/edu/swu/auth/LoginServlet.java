package cn.edu.swu.auth;

import cn.edu.swu.db.DatabaseService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = "/login")
public class LoginServlet extends HttpServlet
{
    public final static String LOGIN_TOKEN_KEY = "LOGIN_TOKEN";
    public final static String LOGIN_TOKEN_VALUE = "success";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException
    {
        // 设置字符编码，防止中文乱码
        req.setCharacterEncoding("UTF-8");

        String user = req.getParameter("user");
        String pass = req.getParameter("pass");
        String captcha = req.getParameter("captcha");  // 新增：获取验证码

        // 校验1：所有字段必填
        if (user == null || user.trim().isEmpty() ||
                pass == null || pass.trim().isEmpty() ||
                captcha == null || captcha.trim().isEmpty())  // 新增：验证码也必填
        {
            res.sendRedirect("./login.html?error=1");
            return;
        }

        // 校验2：验证码校验
        HttpSession session = req.getSession(false);
        if (session == null)
        {
            res.sendRedirect("./login.html?error=4");
            return;
        }

        String sessionCaptcha = (String) session.getAttribute(CaptchaServlet.CAPTCHA_KEY);
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha))
        {
            // 验证码错误或已过期
            res.sendRedirect("./login.html?error=4");
            return;
        }

        // 验证码使用后立即删除，防止重复使用
        session.removeAttribute(CaptchaServlet.CAPTCHA_KEY);

        // 校验3：数据库验证用户名密码
        ServletContext context = req.getServletContext();
        DatabaseService service = (DatabaseService) context.getAttribute(DatabaseService.CONTEXT_KEY);

        try
        {
            List<User> users = service.query(
                    String.format("SELECT * FROM user WHERE name='%s' AND passwd=MD5('%s')", user, pass),
                    new UserResultSetVisitor()
            );

            if (users.size() > 0)
            {
                // 登录成功，设置 Session
                session.setAttribute(LOGIN_TOKEN_KEY, LOGIN_TOKEN_VALUE);
                res.sendRedirect("./books");
            }
            else
            {
                // 用户名或密码错误
                res.sendRedirect("./login.html?error=2");
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            res.sendRedirect("./login.html?error=3");
        }
    }
}
