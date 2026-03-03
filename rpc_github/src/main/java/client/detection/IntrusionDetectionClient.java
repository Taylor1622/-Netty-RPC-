package client.detection;

import domain.DetectionResult;
import domain.VideoData;
import domain.IntrusionTarget;
import service.IntrusionDetectionService;
import util.detection.VideoProcessor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * 入侵检测客户端
 * 向服务端发送视频帧进行检测
 */
public class IntrusionDetectionClient {

    public static void main(String[] args) {
        try {
            // 1. 构建Netty RPC客户端
            NettyRPCClient rpcClient = new NettyRPCClient("127.0.0.1", 8899);

            // 2. 创建客户端代理
            ClientProxy rpcClientProxy = new ClientProxy(rpcClient);

            // 3. 获取服务代理
            IntrusionDetectionService detectionService = rpcClientProxy.getProxy(IntrusionDetectionService.class);

            System.out.println("=== 入侵检测客户端启动 ===");

            // 4. 设置检测区域
            double[][] areaPoints = {
                    {100f, 100f}, {500f, 100f}, {500f, 400f}, {100f, 400f}
            };

            // 调用方法前打印 areaPoints 信息（排查是否传参错误）
            System.out.println("areaPoints 长度：" + areaPoints.length);
            for (double[] point : areaPoints) {
                System.out.println("点坐标：" + Arrays.toString(point));
            }

            boolean areaSet = detectionService.setIntrusionArea(areaPoints, 1);
            System.out.println("入侵检测区域设置: " + (areaSet ? "成功" : "失败"));

            // 5. 发送视频帧进行检测
            sendTestFrame(detectionService);

        } catch (Exception e) {
            System.err.println("客户端运行异常: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void sendTestFrame(IntrusionDetectionService service) {
        try {
            // 读取测试图片
            String testImagePath = "D:\\all_project_work\\rpc\\rpc_github\\src\\main\\resources\\test_images\\sample_frame.jpg";
            File file = new File(testImagePath);
            if (!file.exists()) {
                System.out.println("测试图片不存在: " + testImagePath);
                return;
            }

            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                System.out.println("无法读取图片");
                return;
            }

            // 转字节数组
            byte[] frameData = Files.readAllBytes(Paths.get(testImagePath));

            // 构建 VideoData
            VideoData videoData = VideoData.builder()
                    .frameData(frameData)
                    .frameNumber(1)
                    .timestamp(System.currentTimeMillis())
                    .width(image.getWidth())
                    .height(image.getHeight())
                    .format("jpg")
                    .build();

            System.out.println("发送视频帧进行检测，尺寸: " + image.getWidth() + "x" + image.getHeight());

            // 调用服务
            DetectionResult result = service.detectIntrusion(videoData);

            // 输出结果
            System.out.println("=== 检测结果 ===");
            System.out.println("处理时间: " + result.getProcessingTime() + "ms");
            System.out.println("检测目标数量: " + result.getIntrusionTargets().size());
            System.out.println("是否存在入侵: " + result.isHasIntrusion());

            if (result.isHasIntrusion()) {
                result.getIntrusionTargets().stream()
                        .filter(IntrusionTarget::isIntrusion)
                        .forEach(target -> {
                            System.out.println("⚠️ 入侵目标 ID: " + target.getTargetId());
                            System.out.println("  类别: " + target.getClassName());
                            System.out.println("  置信度: " + target.getConfidence());
                            System.out.println("  位置: [" +
                                    target.getBbox()[0] + ", " + target.getBbox()[1] + ", " +
                                    target.getBbox()[2] + ", " + target.getBbox()[3] + "]");
                        });
            }

            // 保存处理后图像
            if (result.getProcessedFrameData() != null) {
                BufferedImage processedImage = VideoProcessor.bytesToImage(result.getProcessedFrameData());
                if (processedImage != null) {
                    File outputFile = new File("output/processed_frame_" + result.getFrameNumber() + ".jpg");
                    outputFile.getParentFile().mkdirs();
                    ImageIO.write(processedImage, "jpg", outputFile);
                    System.out.println("处理后的图像已保存到: " + outputFile.getAbsolutePath());
                }
            }

        } catch (IOException e) {
            System.err.println("读取图片失败: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("检测异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
}