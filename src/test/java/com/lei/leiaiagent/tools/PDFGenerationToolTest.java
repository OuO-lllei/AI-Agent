package com.lei.leiaiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PDFGenerationToolTest {

    @Test
    void generatePDF() {
        PDFGenerationTool tool = new PDFGenerationTool();
        String fileName = "如何学好 Spring AI.pdf";
        String content = "如何学好 Spring AI 呢？芜湖芜湖芜湖？";
        String result = tool.generatePDF(fileName, content);
        assertNotNull(result);
    }
}