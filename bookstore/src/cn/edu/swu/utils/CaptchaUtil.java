package cn.edu.swu.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Random;

public class CaptchaUtil
{
    // 验证码字符集（去掉容易混淆的字符：0、O、1、I、l）
    private static final String CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";

    // 验证码长度
    private static final int CODE_LENGTH = 4;

    // 图片宽度
    private static final int WIDTH = 120;

    // 图片高度
    private static final int HEIGHT = 40;

    // 干扰线数量
    private static final int LINE_COUNT = 5;

    // 随机数生成器
    private static final Random RANDOM = new Random();

    /**
     * 生成随机验证码文本
     */
    public static String generateCode()
    {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++)
        {
            code.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return code.toString();
    }

    /**
     * 生成验证码图片并写入输出流
     * @param code 验证码文本
     * @param out 输出流
     */
    public static void generateImage(String code, OutputStream out) throws IOException
    {
        // 创建画布
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // 设置抗锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 填充背景色（淡蓝色）
        g.setColor(new Color(240, 248, 255));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // 绘制干扰线
        drawLines(g);

        // 绘制验证码
        drawCode(g, code);

        // 释放资源
        g.dispose();

        // 输出图片
        ImageIO.write(image, "JPEG", out);
    }

    /**
     * 绘制干扰线
     */
    private static void drawLines(Graphics2D g)
    {
        for (int i = 0; i < LINE_COUNT; i++)
        {
            int x1 = RANDOM.nextInt(WIDTH);
            int y1 = RANDOM.nextInt(HEIGHT);
            int x2 = RANDOM.nextInt(WIDTH);
            int y2 = RANDOM.nextInt(HEIGHT);

            g.setColor(getRandomColor(150, 200));
            g.setStroke(new BasicStroke(1.5f));
            g.drawLine(x1, y1, x2, y2);
        }
    }

    /**
     * 绘制验证码文本
     */
    private static void drawCode(Graphics2D g, String code)
    {
        int x = 10;
        for (int i = 0; i < code.length(); i++)
        {
            // 随机字体
            String[] fonts = {"Arial", "Courier New", "Times New Roman"};
            String fontName = fonts[RANDOM.nextInt(fonts.length)];
            int fontSize = 28 + RANDOM.nextInt(8);
            g.setFont(new Font(fontName, Font.BOLD, fontSize));

            // 随机颜色（深色）
            g.setColor(getRandomColor(50, 120));

            // 随机旋转角度
            double angle = (RANDOM.nextDouble() - 0.5) * 0.4;
            g.rotate(angle, x, HEIGHT / 2);

            // 绘制字符
            g.drawString(String.valueOf(code.charAt(i)), x, HEIGHT / 2 + 10);

            // 旋转回来
            g.rotate(-angle, x, HEIGHT / 2);

            x += 25;
        }
    }

    /**
     * 生成随机颜色
     */
    private static Color getRandomColor(int min, int max)
    {
        int r = min + RANDOM.nextInt(max - min);
        int g = min + RANDOM.nextInt(max - min);
        int b = min + RANDOM.nextInt(max - min);
        return new Color(r, g, b);
    }
}
