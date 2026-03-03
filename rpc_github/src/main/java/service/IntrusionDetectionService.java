package service;

import domain.DetectionResult;
import domain.VideoData;

/**
 * 入侵检测服务接口
 * 提供基于YOLO+DeepSORT的入侵检测功能
 */
public interface IntrusionDetectionService {

    /**
     * 处理单个视频帧进行入侵检测
     * @param videoData 视频帧数据
     * @return 检测结果
     */
    DetectionResult detectIntrusion(VideoData videoData);

    /**
     * 设置入侵检测区域
     * @param areaPoints 区域顶点坐标数组 [[x1,y1], [x2,y2], ...]
     * @param areaId 区域ID
     * @return 是否设置成功
     */
    boolean setIntrusionArea(double[][] areaPoints, int areaId);

    /**
     * 清除入侵检测区域
     * @param areaId 区域ID
     * @return 是否清除成功
     */
    boolean clearIntrusionArea(int areaId);

    /**
     * 获取当前模型状态
     * @return 模型状态信息
     */
    String getModelStatus();

    /**
     * 重置跟踪器
     * @return 是否重置成功
     */
    boolean resetTracker();
}
