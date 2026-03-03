package service.impl;

import ai.onnxruntime.OrtException;
import domain.DetectionResult;
import domain.IntrusionTarget;
import domain.VideoData;
import service.IntrusionDetectionService;
import util.detection.OnnxModelManager;
import util.detection.VideoProcessor;
import lombok.extern.slf4j.Slf4j;

import java.awt.image.BufferedImage;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 入侵检测服务实现类
 * 基于YOLO+DeepSORT实现入侵检测功能
 */
@Slf4j
public class IntrusionDetectionServiceImpl implements IntrusionDetectionService {

    private OnnxModelManager modelManager;
    private Map<Integer, double[][]> intrusionAreas; // 入侵检测区域
    private int targetCounter = 0; // 目标计数器

    // 修复：声明抛出异常或捕获异常
    public IntrusionDetectionServiceImpl() throws OrtException {
        try {
            this.modelManager = new OnnxModelManager();
            this.intrusionAreas = new ConcurrentHashMap<>();
            initializeModels();
        } catch (OrtException e) {
            log.error("Failed to initialize intrusion detection service", e);
            throw e; // 重新抛出异常
        }
    }

    /**
     * 初始化模型
     */
    private void initializeModels() {
        try {
            // 加载YOLO模型（需要替换为实际的模型路径）
            modelManager.loadYoloModel("models/yolov5s.onnx");
//            // 加载DeepSORT模型
//            modelManager.loadDeepsortModel("models/deepsort.onnx");
            log.info("Models initialized successfully");
        } catch (Exception e) {
            log.error("Failed to initialize models", e);
        }
    }

    @Override
    public DetectionResult detectIntrusion(VideoData videoData) {
        log.info("detectIntrusion called, frameNumber={}", videoData.getFrameNumber());
        long startTime = System.currentTimeMillis();

        try {
            // 将字节数据转换为图像
            BufferedImage image = VideoProcessor.bytesToImage(videoData.getFrameData());
            if (image == null) {
                throw new RuntimeException("Failed to decode image data");
            }

            // 执行目标检测
            List<IntrusionTarget> detections = modelManager.detectObjects(
                    videoData.getFrameData(),
                    videoData.getWidth(),
                    videoData.getHeight()
            );

            // 执行目标跟踪
//            List<IntrusionTarget> trackedTargets = modelManager.trackObjects(detections);
            List<IntrusionTarget> trackedTargets = detections; // 临时替代 DeepSORT

            // 分析入侵行为
            analyzeIntrusion(trackedTargets);

            // 在图像上绘制检测框
            BufferedImage processedImage = VideoProcessor.drawDetections(image, trackedTargets);

            // 转换回字节数组
            byte[] processedFrameData = VideoProcessor.imageToBytes(processedImage, videoData.getFormat());

            long processingTime = System.currentTimeMillis() - startTime;

            DetectionResult result = DetectionResult.builder()
                    .processedFrameData(processedFrameData)
                    .intrusionTargets(trackedTargets)
                    .frameNumber(videoData.getFrameNumber())
                    .processingTime(processingTime)
                    .hasIntrusion(trackedTargets.stream().anyMatch(IntrusionTarget::isIntrusion))
                    .build();

            log.info("Returning DetectionResult: frameNumber={}, targets={}",
                    result.getFrameNumber(), result.getIntrusionTargets().size());

            return result;

        } catch (Exception e) {
            log.error("Error during intrusion detection", e);
            throw new RuntimeException("Intrusion detection failed", e);
        }
    }

    /**
     * 分析入侵行为
     */
    private void analyzeIntrusion(List<IntrusionTarget> targets) {
        for (IntrusionTarget target : targets) {
            target.setTargetId(++targetCounter);

            // 检查目标是否在任何入侵区域内
            boolean isInAnyArea = false;
            Integer areaId = null;

            for (Map.Entry<Integer, double[][]> entry : intrusionAreas.entrySet()) {
                double[][] areaDouble = entry.getValue(); // 服务端存储的double[][]区域
                float[] centerPointFloat = target.getCenterPoint(); // 原本的float[]中心点

                if (centerPointFloat != null) {
                    // 关键：将double[][]的区域转换为float[][]，适配isPointInPolygon方法
                    float[][] areaFloat = convertDouble2DToFloat2D(areaDouble);

                    // 此时参数类型完全匹配：float[] + float[][]
                    if (VideoProcessor.isPointInPolygon(centerPointFloat, areaFloat)) {
                        isInAnyArea = true;
                        areaId = entry.getKey();
                        break;
                    }
                }
            }

            // 判断是否为入侵目标（可以根据具体需求调整条件）
            boolean isIntrusion = isInAnyArea &&
                    "person".equals(target.getClassName()) &&
                    target.getConfidence() > 0.7f;

            target.setIntrusion(isIntrusion);
            target.setIntrusionAreaId(areaId);
        }
    }

    /**
     * 工具方法：将double[][]转换为float[][]（抽成独立方法，提高复用性）
     */
    private float[][] convertDouble2DToFloat2D(double[][] doubleArray) {
        if (doubleArray == null) {
            return null;
        }
        float[][] floatArray = new float[doubleArray.length][];
        for (int i = 0; i < doubleArray.length; i++) {
            if (doubleArray[i] == null) {
                floatArray[i] = null;
                continue;
            }
            floatArray[i] = new float[doubleArray[i].length];
            for (int j = 0; j < doubleArray[i].length; j++) {
                // double转float，精度损失可忽略（坐标值无需超高精度）
                floatArray[i][j] = (float) doubleArray[i][j];
            }
        }
        return floatArray;
    }

    @Override
    public boolean setIntrusionArea(double[][] areaPoints, int areaId) {
        try {
            if (areaPoints == null || areaPoints.length < 3) {
                System.out.println("areaPoints == null || areaPoints.length < 3");
                log.warn("Invalid area points for area ID: {}", areaId);
                return false;
            }

            // 新增：打印调试信息，确认执行到这一步
            System.out.println("准备将 areaId=" + areaId + " 的区域存入 intrusionAreas");

            intrusionAreas.put(areaId, areaPoints);
            log.info("Intrusion area {} set with {} points", areaId, areaPoints.length);
            return true; // ✅ 确保返回 true
        } catch (Exception e) {
            // 关键：打印完整的异常信息（类型+消息+堆栈）
            System.out.println("===== 捕获到异常 =====");
            System.out.println("异常类型：" + e.getClass().getName());
            System.out.println("异常消息：" + e.getMessage());
            System.out.println("===== 异常堆栈 =====");
            e.printStackTrace(); // 打印完整堆栈，定位具体报错行
            log.error("Error setting intrusion area {}", areaId, e);
            return false;
        }
    }

    @Override
    public boolean clearIntrusionArea(int areaId) {
        try {
            boolean removed = intrusionAreas.remove(areaId) != null;
            if (removed) {
                log.info("Intrusion area {} cleared", areaId);
            } else {
                log.warn("Intrusion area {} not found", areaId);
            }
            return removed;
        } catch (Exception e) {
            log.error("Error clearing intrusion area {}", areaId, e);
            return false;
        }
    }

    @Override
    public String getModelStatus() {
        StringBuilder status = new StringBuilder();
        status.append("Model Status:\n");
        status.append("- YOLO Model: ").append(modelManager.getYoloSession() != null ? "Loaded" : "Not Loaded").append("\n");
        status.append("- DeepSORT Model: ").append(modelManager.getDeepsortSession() != null ? "Loaded" : "Not Loaded").append("\n");
        status.append("- Intrusion Areas: ").append(intrusionAreas.size()).append(" configured\n");
        return status.toString();
    }

    @Override
    public boolean resetTracker() {
        try {
            targetCounter = 0;
            // 重新初始化跟踪器逻辑
            log.info("Tracker reset successfully");
            return true;
        } catch (Exception e) {
            log.error("Error resetting tracker", e);
            return false;
        }
    }

    /**
     * 关闭资源
     */
    public void close() {
        if (modelManager != null) {
            modelManager.close();
        }
    }
}

