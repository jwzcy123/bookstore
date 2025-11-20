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

@WebServlet(urlPatterns = "/register")
public class RegisterServlet extends HttpServlet
{

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException
    {
        req.setCharacterEncoding("UTF-8");

        String user = req.getParameter("user");
        String pass = req.getParameter("pass");
        String repass = req.getParameter("repass");

        if (user == null || user.trim().isEmpty() ||
                pass == null || pass.trim().isEmpty() ||
                repass == null || repass.trim().isEmpty())
        {
            // 所有字段必填
            res.sendRedirect("./register.html?error=1");
            return;
        }

        if (!pass.equals(repass))
        {
            // 两次密码不一致
            res.sendRedirect("./register.html?error=2");
            return;
        }

        ServletContext context = req.getServletContext();
        DatabaseService service = (DatabaseService) context.getAttribute(DatabaseService.CONTEXT_KEY);

        try
        {
            //只查用户名，不查密码
            List<User> users = service.query(
                    String.format("SELECT * FROM user WHERE name='%s'", user),
                    new UserResultSetVisitor()
            );

            if (users.size() > 0)
            {
                // 用户名已被注册
                res.sendRedirect("./register.html?error=3");
                return;
            }

            service.execute(
                    String.format("INSERT INTO user (name, passwd) VALUES ('%s', MD5('%s'))", user, pass)
            );

            // 注册成功
            res.sendRedirect("./login.html?msg=success");
        }
        catch (SQLException | IOException e)
        {
            e.printStackTrace();
            res.sendRedirect("./register.html?error=注册失败，请稍后重试");
        }
    }
}
