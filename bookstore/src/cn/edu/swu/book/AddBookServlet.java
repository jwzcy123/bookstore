package cn.edu.swu.book;

import cn.edu.swu.db.DatabaseService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.fileupload2.core.DiskFileItem;
import org.apache.commons.fileupload2.core.DiskFileItemFactory;
import org.apache.commons.fileupload2.jakarta.servlet5.JakartaServletDiskFileUpload;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@WebServlet(urlPatterns = "/addBook")
public class AddBookServlet extends HttpServlet {

    // 上传配置常量
    private static final int MEMORY_THRESHOLD   = 1024 * 1024 * 3;  // 3MB
    private static final long MAX_FILE_SIZE      = 1024 * 1024 * 40; // 40MB
    private static final long MAX_REQUEST_SIZE   = 1024 * 1024 * 50; // 50MB
    private static final String UPLOAD_DIRECTORY = "upload";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {

        //检测是否为多媒体上传
        if (!JakartaServletDiskFileUpload.isMultipartContent(request))
        {
            response.getWriter().println("Error: 表单必须包含 enctype=multipart/form-data");
            return;
        }

        // 定义变量存储表单数据
        String name = null;
        String author = null;
        String price = null;
        String memo = null;
        String publish = null;
        String pictureFileName = null;

        try {
            // 配置工厂
            DiskFileItemFactory factory = DiskFileItemFactory.builder()
                    .setBufferSize(MEMORY_THRESHOLD) // 设置内存临界值
                    .setPath(Path.of(System.getProperty("java.io.tmpdir"))) // 设置临时目录
                    .get();

            // 创建文件上传处理器
            JakartaServletDiskFileUpload upload = new JakartaServletDiskFileUpload(factory);
            upload.setFileSizeMax(MAX_FILE_SIZE);   // 设置最大文件限制
            upload.setSizeMax(MAX_REQUEST_SIZE);    // 设置最大请求限制

            // 解析请求
            List<DiskFileItem> items = upload.parseRequest(request);

            // 迭代表单数据
            if (items != null && !items.isEmpty()) {
                for (DiskFileItem item : items) {

                    if (item.isFormField()) {
                        // 处理普通表单字段 (书名、价格等)
                        String fieldName = item.getFieldName();
                        // 使用 UTF-8 解决中文乱码
                        String value = item.getString(StandardCharsets.UTF_8);

                        switch (fieldName)
                        {
                            case "name": name = value; break;
                            case "author": author = value; break;
                            case "price": price = value; break;
                            case "memo": memo = value; break;
                            case "publish": publish = value; break;
                        }

                    }
                    else
                    {
                        // 处理文件字段 (picture)
                        if ("picture".equals(item.getFieldName()) && item.getSize() > 0) {
                            // 获取原始文件名
                            String originalName = item.getName();
                            if (originalName != null && !originalName.isEmpty()) {
                                // 生成 UUID 文件名防止重名
                                String ext = originalName.substring(originalName.lastIndexOf("."));
                                pictureFileName = UUID.randomUUID().toString() + ext;

                                // 构造保存路径 (相对 WebRoot/upload)
                                String uploadPath = request.getServletContext().getRealPath("./")
                                        + File.separator + UPLOAD_DIRECTORY;

                                File uploadDir = new File(uploadPath);
                                if (!uploadDir.exists()) {
                                    uploadDir.mkdirs();
                                }

                                // 保存文件到硬盘
                                // uploadPath + File.separator + pictureFileName
                                item.write(Path.of(uploadPath, pictureFileName));
                                System.out.println("图片已保存至: " + uploadPath + File.separator + pictureFileName);
                            }
                        }
                    }
                }
            }

            // 数据存入数据库
            // 处理价格转换异常
            double priceVal = 0.0;
            try {
                if (price != null && !price.isEmpty()) priceVal = Double.parseDouble(price);
            } catch (NumberFormatException e) { /* 忽略, 默认为0 */ }

            ServletContext context = request.getServletContext();
            DatabaseService dbService = (DatabaseService) context.getAttribute(DatabaseService.CONTEXT_KEY);

            // 拼接 SQL (注意：pictureFileName 如果没传图则是 null)
            String insertSQL = "INSERT INTO books (name, author, price, memo, publish, picture) " +
                    "VALUES ('%s', '%s', %s, '%s', '%s', '%s')";

            // 执行插入
            dbService.execute(String.format(insertSQL, name, author, priceVal, memo, publish, pictureFileName));

            // 成功后跳转
            response.sendRedirect("./books");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ServletException("上传失败: " + ex.getMessage());
        }
    }
}