package domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 视频数据传输对象
 * 用于客户端向服务端传输视频数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoData implements Serializable {
    // 视频帧数据（字节数组）
    private byte[] frameData;

    // 帧编号
    private int frameNumber;

    // 时间戳
    private long timestamp;

    // 视频宽度
    private int width;

    // 视频高度
    private int height;

    // 视频格式
    private String format;
}
