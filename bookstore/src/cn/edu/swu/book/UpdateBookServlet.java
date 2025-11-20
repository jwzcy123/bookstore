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

// 导入 FileUpload 2.0 相关包 (和你AddBookServlet保持一致)
import org.apache.commons.fileupload2.core.DiskFileItem;
import org.apache.commons.fileupload2.core.DiskFileItemFactory;
import org.apache.commons.fileupload2.jakarta.servlet5.JakartaServletDiskFileUpload;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@WebServlet(urlPatterns = "/updateBook")
public class UpdateBookServlet extends HttpServlet
{
    // 上传配置
    private static final int MEMORY_THRESHOLD   = 1024 * 1024 * 3;
    private static final long MAX_FILE_SIZE     = 1024 * 1024 * 40;
    private static final long MAX_REQUEST_SIZE  = 1024 * 1024 * 50;

    // GET 方法：显示修改表单
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException
    {
        String id = request.getParameter("id");
        ServletContext context = this.getServletContext();
        DatabaseService dbService = (DatabaseService)context.getAttribute(DatabaseService.CONTEXT_KEY);
        String selectSQL = "select * from books where id = " + id;

        try {
            List<Book> books = dbService.query(selectSQL, new BookResultSetVisitor());
            if (books.isEmpty()) {
                response.sendRedirect("./books");
                return;
            }
            Book b = books.get(0);

            // 处理当前图片路径，如果没有图片则显示默认文字或占位图
            String currentPic = b.getPicture();
            String imgTag = "";
            if (currentPic != null && !currentPic.isEmpty()) {
                imgTag = String.format("<br><img src='./upload/%s' style='height:100px; border:1px solid #ddd; margin-top:5px;'><br><span style='font-size:12px; color:#666;'>当前封面</span>", currentPic);
            } else {
                imgTag = "<br><span style='font-size:12px; color:#999;'>暂无封面</span>";
            }

            String template = """
    <form action="./updateBook" method="post" enctype="multipart/form-data" class="book-form">
        <input type="hidden" name="id" value="%s">
        
        <div class="form-group">
            <label for="name">书名：</label>
            <input type="text" id="name" name="name" value="%s">
        </div>
        <div class="form-group">
            <label for="author">作者：</label>
            <input type="text" id="author" name="author" value="%s">
        </div>
        <div class="form-group">
            <label for="price">价格：</label>
            <input type="text" id="price" name="price" value="%s">
        </div>
        <div class="form-group">
            <label for="memo">备注：</label>
            <textarea id="memo" name="memo">%s</textarea>
        </div>
        <div class="form-group">
            <label for="publish">日期：</label>
            <input type="text" id="publish" name="publish" value="%s">
        </div>
        
        <div class="form-group">
            <label for="picture">封面：</label>
            %s
            <input type="file" id="picture" name="picture" style="margin-top:10px;">
            <p style="font-size:12px; color:red;">如果不修改图片，请留空</p>
        </div>

        <br>
        <input type="submit" value="保存修改" class="form-submit-button">
    </form>
            """;

            response.setContentType("text/html");
            response.setCharacterEncoding("UTF-8");
            try(Writer writer = response.getWriter()) {
                // 注意参数顺序：id, name, author, price, memo, publish, imgTag
                String form = String.format(template,
                        b.getId(), b.getName(), b.getAuthor(), b.getPrice(), b.getMemo(), b.getPublish(), imgTag);
                String html = HtmlHelper.wrapHtml(form);
                writer.write(html);
                writer.flush();
            }
        } catch (IOException | SQLException e) {
            throw new ServletException(e);
        }
    }

    // POST 方法：处理更新逻辑 (包含文件上传)
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // 1. 检查 multipart
        if (!JakartaServletDiskFileUpload.isMultipartContent(request)) {
            response.getWriter().write("Error: 表单缺少 enctype=multipart/form-data");
            return;
        }

        String id = null;
        String name = null;
        String author = null;
        String price = null;
        String memo = null;
        String publish = null;
        String newFileName = null; // 新上传的文件名

        try {
            // 2. 配置文件上传解析器 (使用 FileUpload 2.0)
            DiskFileItemFactory factory = DiskFileItemFactory.builder()
                    .setBufferSize(MEMORY_THRESHOLD)
                    .setPath(Path.of(System.getProperty("java.io.tmpdir")))
                    .get();

            JakartaServletDiskFileUpload upload = new JakartaServletDiskFileUpload(factory);
            upload.setFileSizeMax(MAX_FILE_SIZE);
            upload.setSizeMax(MAX_REQUEST_SIZE);

            // 3. 解析请求
            List<DiskFileItem> items = upload.parseRequest(request);

            if (items != null) {
                for (DiskFileItem item : items) {
                    if (item.isFormField()) {
                        // === 获取普通字段 ===
                        // 必须用 UTF-8 读取，否则中文乱码
                        String fieldName = item.getFieldName();
                        String value = item.getString(StandardCharsets.UTF_8);

                        switch (fieldName) {
                            case "id": id = value; break; // 注意：ID 也是从这里取出来的
                            case "name": name = value; break;
                            case "author": author = value; break;
                            case "price": price = value; break;
                            case "memo": memo = value; break;
                            case "publish": publish = value; break;
                        }
                    } else {
                        // === 获取文件字段 ===
                        if ("picture".equals(item.getFieldName()) && item.getSize() > 0) {
                            String originalName = item.getName();
                            if (originalName != null && !originalName.isEmpty()) {
                                String ext = originalName.substring(originalName.lastIndexOf("."));
                                newFileName = UUID.randomUUID().toString() + ext;

                                String uploadPath = this.getServletContext().getRealPath("/upload");
                                File uploadDir = new File(uploadPath);
                                if (!uploadDir.exists()) uploadDir.mkdirs();

                                item.write(Path.of(uploadPath, newFileName));
                            }
                        }
                    }
                }
            }

            // 4. 构造 SQL 语句
            ServletContext context = this.getServletContext();
            DatabaseService dbService = (DatabaseService)context.getAttribute(DatabaseService.CONTEXT_KEY);

            // 处理价格转换 (防止空值报错)
            double priceVal = (price != null && !price.isEmpty()) ? Double.parseDouble(price) : 0.0;

            String updateSQL;

            // 关键逻辑：
            // 如果用户上传了新图片(newFileName不为空)，更新 picture 字段
            // 如果用户没传(newFileName为空)，则不修改 picture 字段，保留原图
            if (newFileName != null) {
                String sqlTemplate = "update books set name='%s', author='%s', price=%s, memo='%s', publish='%s', picture='%s' where id=%s";
                updateSQL = String.format(sqlTemplate, name, author, priceVal, memo, publish, newFileName, id);
            } else {
                String sqlTemplate = "update books set name='%s', author='%s', price=%s, memo='%s', publish='%s' where id=%s";
                updateSQL = String.format(sqlTemplate, name, author, priceVal, memo, publish, id);
            }

            // 5. 执行更新
            dbService.execute(updateSQL);

            response.sendRedirect("./books");

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("更新失败: " + e.getMessage());
        }
    }
}