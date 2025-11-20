package cn.edu.swu.book;

import cn.edu.swu.db.DatabaseService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig; // 【关键】导入原生注解
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part; // 【关键】导入原生 Part 接口

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet(urlPatterns = "/updateBook3333")
@MultipartConfig( // 【核心】必须加这个注解，Tomcat 才会自动解析文件
        fileSizeThreshold = 1024 * 1024 * 3, // 3MB
        maxFileSize = 1024 * 1024 * 40,      // 40MB
        maxRequestSize = 1024 * 1024 * 50    // 50MB
)
public class UpdateNew extends HttpServlet {

    // doGet 方法保持不变，为了节省篇幅省略...
    // 你可以直接保留你原来的 doGet 代码
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException {
        // ... (这里保留你之前的 doGet 代码) ...
    }

    // 【重点看这里】完全重写的 doPost
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 设置编码 (必须在获取参数前设置)
        request.setCharacterEncoding("UTF-8");

        // 2. 【现代写法的优势】直接获取文本参数！
        // 即使是 multipart/form-data，加上 @MultipartConfig 后，getParameter 依然有效！
        String id = request.getParameter("id");
        String name = request.getParameter("name");
        String author = request.getParameter("author");
        String price = request.getParameter("price");
        String memo = request.getParameter("memo");
        String publish = request.getParameter("publish");

        // 3. 【现代写法的优势】直接获取文件 Part
        Part filePart = request.getPart("picture"); // name="picture"
        String newFileName = null;

        // 判断是否有文件上传 (大小大于0)
        if (filePart != null && filePart.getSize() > 0) {
            // 生成文件名
            String submittedFileName = filePart.getSubmittedFileName();
            String ext = submittedFileName.substring(submittedFileName.lastIndexOf("."));
            newFileName = UUID.randomUUID().toString() + ext;

            // 保存文件
            String uploadPath = this.getServletContext().getRealPath("/upload");
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            // 原生写入方法，极其简单
            filePart.write(uploadPath + File.separator + newFileName);
        }

        // 4. 数据库操作 (逻辑不变)
        ServletContext context = this.getServletContext();
        DatabaseService dbService = (DatabaseService) context.getAttribute(DatabaseService.CONTEXT_KEY);

        double priceVal = (price != null && !price.isEmpty()) ? Double.parseDouble(price) : 0.0;
        String updateSQL;

        try {
            if (newFileName != null) {
                // 如果传了新图，更新 picture 字段
                String sqlTemplate = "update books set name='%s', author='%s', price=%s, memo='%s', publish='%s', picture='%s' where id=%s";
                updateSQL = String.format(sqlTemplate, name, author, priceVal, memo, publish, newFileName, id);
            } else {
                // 如果没传新图，不更新 picture 字段
                String sqlTemplate = "update books set name='%s', author='%s', price=%s, memo='%s', publish='%s' where id=%s";
                updateSQL = String.format(sqlTemplate, name, author, priceVal, memo, publish, id);
            }

            dbService.execute(updateSQL);
            response.sendRedirect("./books");

        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("更新失败: " + e.getMessage());
        }
    }
}