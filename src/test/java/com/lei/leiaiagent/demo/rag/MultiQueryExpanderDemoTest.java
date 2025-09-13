package com.lei.leiaiagent.demo.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.rag.Query;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// 1. 加注解
@SpringBootTest
class MultiQueryExpanderDemoTest {

    // 2. 注入拓展问题 Demo 的 bean
    @Resource
    private MultiQueryExpanderDemo multiQueryExpanderDemo;

    @Test
    void expand() {
        // 3. 调用方法
        List<Query> queries = multiQueryExpanderDemo.expand("如何能从一个普通的程序猿成长为架构师呢？");
        // 4. 断言
        Assertions.assertNotNull(queries);
    }
}