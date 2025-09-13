package com.lei.leiaiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FileOperationToolTest {

    @Test
    void readFile() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        String fileName = "blog.txt";
        String s = fileOperationTool.readFile(fileName);
        Assertions.assertNotNull(s);
    }

    @Test
    void writeFile() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        String fileName = "blog.txt";
        String content = "xiaolei666";
        String s = fileOperationTool.writeFile(fileName, content);
        Assertions.assertNotNull(s);
    }
}