package domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

// RPC 版本2
//背景知识
//代码解耦
//线程池
//本节问题：
//如果一个服务端要提供多个服务的接口， 例如新增一个BlogService，怎么处理?

// 版本升级过程
// 更新前的工作： 更新一个新的服务接口样例和pojo类

// v2.0 : pojo类
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Blog implements Serializable {
    private Integer id;
    private Integer useId;
    private String title;
}
