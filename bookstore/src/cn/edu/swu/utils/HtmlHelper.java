package cn.edu.swu.utils;

import cn.edu.swu.book.Book;

import java.util.List;

public class HtmlHelper {

    public static String wrapHtml(String content) {
        // 注意：这里的链接已经假设你改为了 /addBook，如果不是请自行修改
        String template = """
<html>
    <head>
      <meta charset="utf-8">
      <title>西大网上书城</title>
      <link rel="stylesheet" href="css/bookstore.css" />
      <style>
        /* 简单的图片样式，防止图片太大撑破表格 */
        .book-cover {
            width: 60px; 
            height: 80px;
            object-fit: cover;
            border: 1px solid #ccc;
        }
      </style>
    </head>
<body>
    
    <div class="container">
        
        <header class="page-header">
            <h1>欢迎访问西大网上书城</h1>
            
            <nav class="main-nav">
                <a href="./add_book.html" class="nav-link">添加图书</a>
                <a href="./books" class="nav-link">显示图书</a>
                <a href="./logout" class="nav-link" />退出</a>
            </nav>
            
            <form action="./searchBook" method="get" class="search-form">
                <input type="text" name="content" class="search-input" placeholder="搜索书名或作者...">
                <input type="submit" value="查询" class="search-button">
            </form>
        </header>

        <main class="page-content">
            %s
        </main>
        
    </div>

</body>
</html>
        """;
        return String.format(template, content);
    }


    /**
     * 该函数将传入的图书列表对象转换成 html 的表格
     * @param books
     * @return
     */
    public static String buildBooksTable(List<Book> books) {
        StringBuilder sb = new StringBuilder();
        sb.append("<table class='tb-book'>");
        // 1. 修改表头：在“编号”后面添加“封面”列
        sb.append("<tr>")
                .append("<th>编号</th><th>封面</th><th>名字</th><th>作者</th><th>价格</th><th>备注</th><th>日期</th><th></th><th></th>")
                .append("</tr>");

        // 2. 修改模板：增加一个 %s 用于放图片HTML
        String template = """
            <tr>
                <td align='center'>%s</td>
                <td align='center'>%s</td>
                <td>%s</td>
                <td align='center'>%s</td>
                <td align='center'>%s</td>
                <td>%s</td>
                <td align='center'>%s</td>
                <td align='center'><a href='./deleteBook?id=%s'>删除</a></td>
                <td align='center'><a href='./updateBook?id=%s'>修改</a></td>
            </tr>
        """;

        for (Book b : books) {
            // 3. 构建图片 HTML 逻辑
            String imgHtml = "<span>暂无图片</span>"; // 默认显示文字
            String picName = b.getPicture(); // 获取数据库中存的文件名

            // 判断是否有图片 (非空且长度大于0)
            if (picName != null && !picName.trim().isEmpty()) {
                // 假设 upload 文件夹在 WebRoot 根目录下，路径应为 ./upload/文件名
                imgHtml = String.format("<img src='./upload/%s' class='book-cover' alt='封面'>", picName);
            }

            // 4. 填充参数
            sb.append(String.format(template,
                    b.getId(),
                    imgHtml,          // 填入图片 HTML
                    b.getName(),
                    b.getAuthor(),
                    b.getPrice(),
                    b.getMemo(),
                    b.getPublish(),
                    b.getId(),
                    b.getId()
            ));
        }
        sb.append("</table>");
        return sb.toString();
    }
}