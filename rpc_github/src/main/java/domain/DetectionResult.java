package domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 检测结果对象
 * 包含入侵检测的结果信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetectionResult implements Serializable {
    // 处理后的视频帧数据
    private byte[] processedFrameData;

    // 检测到的入侵目标列表
    private List<IntrusionTarget> intrusionTargets;

    // 帧编号
    private int frameNumber;

    // 处理时间
    private long processingTime;

    // 是否有入侵行为
    private boolean hasIntrusion;
}
