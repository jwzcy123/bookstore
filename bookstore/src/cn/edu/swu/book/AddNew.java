package cn.edu.swu.book;

import cn.edu.swu.db.DatabaseService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig; // 必须导入
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part; // 必须导入

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet(urlPatterns = "/addBook2222")
@MultipartConfig( // 【关键点1】必须加这个注解才能接收文件
        fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 10,      // 10MB
        maxRequestSize = 1024 * 1024 * 50    // 50MB
)
public class AddNew extends HttpServlet
{

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
    {
        // 防止中文乱码
        request.setCharacterEncoding("UTF-8");

        // 1. 获取普通文本参数
        String name = request.getParameter("name");
        String author = request.getParameter("author");
        String price = request.getParameter("price");
        String memo = request.getParameter("memo");
        String publish = request.getParameter("publish");

        // 2. 【关键点2】处理文件上传
        String fileName = null; // 用于存入数据库的文件名
        Part part = request.getPart("picture"); // 获取前端 name="picture" 的文件

        if (part != null && part.getSize() > 0) {
            // 为了防止文件名冲突，使用 UUID 生成新名字
            String submittedFileName = part.getSubmittedFileName();
            // 获取后缀名 (例如 .jpg)
            String ext = submittedFileName.substring(submittedFileName.lastIndexOf("."));
            fileName = UUID.randomUUID().toString() + ext;

            // 获取服务器上 upload 文件夹的绝对路径
            String uploadPath = this.getServletContext().getRealPath("/upload");

            // 如果文件夹不存在，创建它
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 将文件写入磁盘
            part.write(uploadPath + File.separator + fileName);
        }

        // 3. 【关键点3】修改 SQL 语句，增加 picture 字段
        // 注意：如果用户没传图片，fileName 就是 null，数据库里也会存为 null（或者 'null' 字符串，取决于下面的拼接）
        ServletContext context = this.getServletContext();
        DatabaseService dbService = (DatabaseService)context.getAttribute(DatabaseService.CONTEXT_KEY);

        // 这里的 '%s' 对应 fileName。如果 fileName 是 null，拼接出来就是 'null'
        String insertSQL = "insert into books (name, author, price, memo, publish, picture) " +
                "values ('%s', '%s', %s, '%s', '%s', '%s')";

        try
        {
            // 执行插入
            dbService.execute(String.format(insertSQL, name, author, price, memo, publish, fileName));
        }
        catch (SQLException e)
        {
            throw new ServletException(e);
        }

        response.sendRedirect("./books");
    }

}