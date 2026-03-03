package util.detection;

import ai.onnxruntime.*;
import domain.IntrusionTarget;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ONNX模型管理器
 * 管理YOLO和DeepSORT模型的加载和推理
 */
@Slf4j
public class OnnxModelManager {
    private OrtEnvironment env;
    private OrtSession yoloSession;
    private OrtSession deepsortSession;
    private float confidenceThreshold = 0.5f;
    private float nmsThreshold = 0.4f;

    // 方案2：声明抛出异常
    public OnnxModelManager() throws OrtException {
        this.env = OrtEnvironment.getEnvironment();
        // 不需要try-catch，让调用者处理异常
    }

    /**
     * 加载YOLO模型
     * @param modelPath 模型路径
     */
    public void loadYoloModel(String resourcePath) throws Exception {

        InputStream modelStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resourcePath);

        if (modelStream == null) {
            throw new RuntimeException("Model not found in resources: " + resourcePath);
        }

        byte[] modelBytes = modelStream.readAllBytes();

        OrtEnvironment env = OrtEnvironment.getEnvironment();
        this.yoloSession = env.createSession(modelBytes);

    }

    /**
     * 加载DeepSORT模型
     * @param modelPath 模型路径
     */
    public void loadDeepsortModel(String modelPath) {
        try {
            OrtSession.SessionOptions sessionOptions = new OrtSession.SessionOptions();
            this.deepsortSession = env.createSession(modelPath, sessionOptions);
            log.info("DeepSORT model loaded successfully from: {}", modelPath);
        } catch (OrtException e) {
            log.error("Failed to load DeepSORT model from: {}", modelPath, e);
        }
    }

    /**
     * 执行YOLO目标检测
     * @param imageData 图像数据
     * @param imageWidth 图像宽度
     * @param imageHeight 图像高度
     * @return 检测结果
     */
    public List<IntrusionTarget> detectObjects(byte[] imageData, int imageWidth, int imageHeight) {
        List<IntrusionTarget> targets = new ArrayList<>();

        try {
            // 准备输入数据
            float[] inputTensor = preprocessImage(imageData, imageWidth, imageHeight);

            // 创建输入张量 - 修复：使用FloatBuffer
            long[] inputShape = {1, 3, imageHeight, imageWidth};
            java.nio.FloatBuffer floatBuffer = java.nio.FloatBuffer.wrap(inputTensor);
            OnnxTensor input = OnnxTensor.createTensor(env, floatBuffer, inputShape);

            // 执行推理
            OrtSession.Result output = yoloSession.run(Map.of("images", input));

            // 处理输出结果 - 修复：正确处理一维数组
            OnnxValue result = output.get(0);
            if (result instanceof OnnxTensor) {
                // 获取一维浮点数组
                float[] detectionsArray = ((OnnxTensor) result).getFloatBuffer().array();
                // 转换为二维数组格式进行后处理
                targets = postprocessDetections(detectionsArray, imageWidth, imageHeight);
            }

            input.close();
            output.close();

        } catch (OrtException e) {
            log.error("Error during YOLO inference", e);
        }

        return targets;
    }


    /**
     * 图像预处理
     */
    private float[] preprocessImage(byte[] imageData, int width, int height) {
        // 实现图像预处理逻辑
        // 转换为RGB -> 归一化 -> 调整维度顺序等
        float[] tensor = new float[3 * width * height];
        // 这里需要根据实际的图像格式实现预处理
        return tensor;
    }

    /**
     * 检测结果后处理 - 修改参数类型
     */
    private List<IntrusionTarget> postprocessDetections(float[] detections, int width, int height) {
        List<IntrusionTarget> targets = new ArrayList<>();
        // 实现NMS和置信度过滤等后处理逻辑
        // 根据YOLO输出格式解析检测结果
        return targets;
    }

    /**
     * 执行DeepSORT跟踪
     */
    public List<IntrusionTarget> trackObjects(List<IntrusionTarget> detections) {
        // 实现DeepSORT跟踪逻辑
        return detections;
    }

    /**
     * 关闭模型会话
     */
    public void close() {
        try {
            if (yoloSession != null) {
                yoloSession.close();
            }
            if (deepsortSession != null) {
                deepsortSession.close();
            }
            if (env != null) {
                env.close();
            }
        } catch (OrtException e) {
            log.error("Error closing ONNX sessions", e);
        }
    }

    // Getter和Setter方法
    public void setConfidenceThreshold(float threshold) {
        this.confidenceThreshold = threshold;
    }

    public void setNmsThreshold(float threshold) {
        this.nmsThreshold = threshold;
    }

    // 添加缺失的getter方法
    public OrtSession getYoloSession() {
        return yoloSession;
    }

    public OrtSession getDeepsortSession() {
        return deepsortSession;
    }
}
