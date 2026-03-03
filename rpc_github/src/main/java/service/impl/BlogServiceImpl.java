package service.impl;

import domain.Blog;
import service.BlogService;

// RPC 版本2
//背景知识
//代码解耦
//线程池
//本节问题：
//如果一个服务端要提供多个服务的接口， 例如新增一个BlogService，怎么处理?

// 2.0 : 服务端新的服务接口实现类
public class BlogServiceImpl implements BlogService {
    @Override
    public Blog getBlogById(Integer id) {
        Blog blog = Blog.builder().id(id).title("我的博客").useId(22).build();
        System.out.println("客户端查询了"+id+"博客");
        return blog;
    }
}
