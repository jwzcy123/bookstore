package cn.edu.swu.book;

import cn.edu.swu.db.BookResultSetVisitor;
import cn.edu.swu.db.DatabaseService;
import cn.edu.swu.utils.HtmlHelper;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.Writer;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = "/books")
public class BookServlet extends HttpServlet {

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException {
        ServletContext context = request.getServletContext();
        DatabaseService service = (DatabaseService) context.getAttribute(DatabaseService.CONTEXT_KEY);

        // 1. 处理页码
        int page = 1;
        int pageSize = 5; // 每页显示 5 本书
        String pageStr = request.getParameter("page");
        if (pageStr != null && !pageStr.isEmpty()) {
            try {
                page = Integer.parseInt(pageStr);
            } catch (NumberFormatException e) {
                page = 1; // 如果乱输，默认回第一页
            }
        }
        if (page < 1) page = 1;

        // 2. 计算数据库查询的起始位置
        int offset = (page - 1) * pageSize;

        try {
            // 3. 直接拼接 LIMIT 语句实现分页
            String sql = "select * from books order by id desc limit " + offset + ", " + pageSize;

            List<Book> books = service.query(sql, new BookResultSetVisitor());

            response.setContentType("text/html");
            response.setCharacterEncoding("UTF-8");
            try (Writer writer = response.getWriter()) {
                String table = HtmlHelper.buildBooksTable(books);

                // 4. 简单的“上一页 / 下一页”按钮拼接
                // 注意：这里暂时没做总页数判断，一直点下一页如果是空的就显示空表
                StringBuilder pageNav = new StringBuilder();
                pageNav.append("<div style='text-align:center; margin-top:20px;'>");

                if (page > 1) {
                    pageNav.append("<a href='./books?page=").append(page - 1).append("'>上一页</a>&nbsp;&nbsp;");
                }

                pageNav.append("当前第 ").append(page).append(" 页&nbsp;&nbsp;");

                // 只有当当前查询到的数据量等于 pageSize 时，才显示下一页（简单的判断逻辑）
                if (books.size() == pageSize) {
                    pageNav.append("<a href='./books?page=").append(page + 1).append("'>下一页</a>");
                }

                pageNav.append("</div>");

                // 将表格和分页按钮一起包装输出
                String html = HtmlHelper.wrapHtml(table + pageNav.toString());
                writer.write(html);
                writer.flush();
            }
        } catch (IOException | SQLException e) {
            throw new ServletException(e);
        }
    }
}