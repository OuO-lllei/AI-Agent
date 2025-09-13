package com.lei.leiaiagent.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 恋爱大师应用文档加载器
 */
@Component
@Slf4j
public class LoveAppDocumentLoader {

    // 1. Spring 内置的资源解析类, 用于读取 resource 目录下的文档
    private final ResourcePatternResolver resourcePatternResolver;

    // 2. 通过构造函数的方式, 指定解析器解析的资源
    public LoveAppDocumentLoader(ResourcePatternResolver resourcePatternResolver){
        this.resourcePatternResolver = resourcePatternResolver;
    }

    /**
     * 3. 加载多篇 markdown 文档后, 转为 List<Document>
     * @return 元素为 Spring 内置的 Document 列表
     */
    public List<Document> loadMarkdowns(){
        // 返回对象, 表示 markdown 文档被加载后, 得到的内存对象
        List<Document> allDocuments = new ArrayList<>();

        try {
            // 4. 从类路径下, 加载多篇 markdown 文档 (加载可能会失败, 需要捕获异常)
            Resource[] resources = resourcePatternResolver.getResources("classpath:document/*.md");
            // classpath:document/*.md 匹配类路径下所有以 .md 结尾的文件

            // 5. 加载的结果转为 List<Document> 对象
            for(Resource resource : resources){
                // 6. 获取文件名
                String filename = resource.getFilename();
                // 提取文档倒数第 3 和第 2 个字作为标签
                String status = filename.substring(filename.length() - 6, filename.length() - 4);
                // 7. cv 官方文档代码, 指定 markdown 加载器的配置
                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                        // 是否读取分割线(可以下载源码看具体说明)
                        .withHorizontalRuleCreateDocument(true)
                        // 是否读取代码块
                        .withIncludeCodeBlock(false)
                        // 是否读取引用块
                        .withIncludeBlockquote(false)
                        // 8. 以每篇文章的文章名作为额外信息
                        .withAdditionalMetadata("filename", filename)
                        .withAdditionalMetadata("status", status)
                        .build();

                // 9. 创建一个 markdown 加载器, 传入加载的资源单位和配置
                MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource, config);

                // 10. 将加载结果添加到返回的对象列表中
                allDocuments.addAll(markdownDocumentReader.get());
                // markdownDocumentReader.get() 得到一个 List<Document> 对象, 把这个对象的元素全部加到返回值中
            }
        } catch (IOException e) {
            // 11. 处理异常, 打印一个日志即可
            log.error("markdown 文档加载失败", e);
        }

        // 12. 返回加载好的 markdown 文档列表
        return allDocuments;
    }
}
