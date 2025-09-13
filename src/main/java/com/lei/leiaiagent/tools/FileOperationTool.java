package com.lei.leiaiagent.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import com.lei.leiaiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 文件操作工具类 (提供文件读写功能)
 */

public class FileOperationTool {

    private final String FILE_DIR = FileConstant.FILE_SAVE_DIR + "/file";

    @Tool(description = "Read Content from a file")
    public String readFile(@ToolParam(description = "Name of a file to read") String fileName) {
        String filePath = FILE_DIR + "/" + fileName;
        // ctrl + alt + t 可以让指定的代码被如 try catch 的包裹
        try {
            return FileUtil.readUtf8String(filePath);
        } catch (Exception e) {
            return "Error reading file:" + e.getMessage();
        }
    }

    @Tool(description = "Write content to a file")
    public String writeFile(@ToolParam(description = "Name of a file to read") String fileName,
                            @ToolParam(description = "Content to write to the file") String content) {
        String filePath = FILE_DIR + "/" + fileName;

        try {
            // 创建目录 (如果有了就不会重复创建)
            FileUtil.mkdir(FILE_DIR);
            // 写文件到指定文件路径, 没有该文件会创建, 有文件会覆盖而不是写入
            FileUtil.writeUtf8String(content, filePath);
            return "File written successfully to : " + filePath;
        } catch (Exception e) {
            return "Error writing to file : " + e.getMessage();
        }
    }
}
