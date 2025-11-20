package cn.edu.swu.test;

import cn.edu.swu.util.CaptchaUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class CaptchaTest
{
    public static void main(String[] args)
    {
        // 获取项目根目录
        String projectDir = System.getProperty("user.dir");

        // 指定保存路径（项目根目录下的 captcha 文件夹）
        String outputDir = projectDir + File.separator + "captcha_output";

        try
        {
            // 创建目录（如果不存在）
            File dir = new File(outputDir);
            if (!dir.exists())
            {
                boolean created = dir.mkdirs();
                if (created)
                {
                    System.out.println("创建目录：" + outputDir);
                }
            }

            // 生成10张验证码图片
            for (int i = 0; i < 10; i++)
            {
                String code = CaptchaUtil.generateCode();
                String filename = outputDir + File.separator + "captcha_" + code + ".jpg";

                FileOutputStream out = new FileOutputStream(filename);
                CaptchaUtil.generateImage(code, out);
                out.close();

                System.out.println("生成验证码：" + code + " -> " + filename);
            }

            System.out.println("✅ 验证码图片已保存到：" + outputDir);
        }
        catch (IOException e)
        {
            System.err.println("❌ 保存失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
}
