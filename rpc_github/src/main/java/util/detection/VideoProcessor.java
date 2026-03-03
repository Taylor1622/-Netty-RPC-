package util.detection;

import domain.IntrusionTarget;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * 视频处理工具类
 * 处理视频帧的编码解码和绘制检测框
 */
@Slf4j
public class VideoProcessor {

    /**
     * 将字节数组转换为BufferedImage
     */
    public static BufferedImage bytesToImage(byte[] imageData) {
        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(imageData);
            return ImageIO.read(bis);
        } catch (IOException e) {
            log.error("Error converting bytes to image", e);
            return null;
        }
    }

    /**
     * 将BufferedImage转换为字节数组
     */
    public static byte[] imageToBytes(BufferedImage image, String format) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(image, format, bos);
            return bos.toByteArray();
        } catch (IOException e) {
            log.error("Error converting image to bytes", e);
            return null;
        }
    }

    /**
     * 在图像上绘制检测框和标签
     */
    public static BufferedImage drawDetections(BufferedImage image, List<IntrusionTarget> targets) {
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (IntrusionTarget target : targets) {
            float[] bbox = target.getBbox();
            if (bbox != null && bbox.length == 4) {
                int x1 = (int) bbox[0];
                int y1 = (int) bbox[1];
                int x2 = (int) bbox[2];
                int y2 = (int) bbox[3];

                // 根据是否为入侵目标选择颜色
                Color color = target.isIntrusion() ? Color.RED : Color.GREEN;
                g2d.setColor(color);
                g2d.setStroke(new BasicStroke(2));

                // 绘制边界框
                g2d.drawRect(x1, y1, x2 - x1, y2 - y1);

                // 绘制标签
                String label = String.format("%s %.2f ID:%d",
                        target.getClassName(),
                        target.getConfidence(),
                        target.getTargetId());

                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(label);
                int labelHeight = fm.getHeight();

                g2d.fillRect(x1, y1 - labelHeight, labelWidth, labelHeight);
                g2d.setColor(Color.WHITE);
                g2d.drawString(label, x1, y1);
            }
        }

        g2d.dispose();
        return image;
    }

    /**
     * 检查点是否在多边形区域内
     */
    public static boolean isPointInPolygon(float[] point, float[][] polygon) {
        int i, j;
        boolean result = false;
        for (i = 0, j = polygon.length - 1; i < polygon.length; j = i++) {
            if ((polygon[i][1] > point[1]) != (polygon[j][1] > point[1]) &&
                    (point[0] < (polygon[j][0] - polygon[i][0]) * (point[1] - polygon[i][1]) /
                            (polygon[j][1] - polygon[i][1]) + polygon[i][0])) {
                result = !result;
            }
        }
        return result;
    }

    /**
     * 计算两个点之间的距离
     */
    public static double calculateDistance(float[] point1, float[] point2) {
        return Math.sqrt(Math.pow(point1[0] - point2[0], 2) +
                Math.pow(point1[1] - point2[1], 2));
    }
}

