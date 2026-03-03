package domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 入侵目标对象
 * 表示检测到的一个入侵目标
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntrusionTarget implements Serializable {
    // 目标ID（用于跟踪）
    private int targetId;

    // 目标类别
    private String className;

    // 置信度
    private float confidence;

    // 边界框坐标 [x1, y1, x2, y2]
    private float[] bbox;

    // 目标中心点坐标
    private float[] centerPoint;

    // 是否为入侵目标
    private boolean isIntrusion;

    // 入侵区域ID（如果在指定区域内）
    private Integer intrusionAreaId;
}
