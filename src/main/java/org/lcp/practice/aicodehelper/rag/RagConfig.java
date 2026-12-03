package org.lcp.practice.aicodehelper.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class RagConfig {

    @Resource
    private EmbeddingModel qwenEmbeddingModel;

    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;

    @Bean
    public EmbeddingStoreContentRetriever ragContentRetriever() {
        // 加载文档
        List<Document> documents = FileSystemDocumentLoader.loadDocuments("src/main/resources/docs");
        // 文档切割 覆盖率 1000,200
        DocumentByParagraphSplitter documentSplitter = new DocumentByParagraphSplitter(1000,200);
        // 向量存储 将片转为向量并存入数据库
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder().documentSplitter(documentSplitter)
                .embeddingStore(embeddingStore)
                .embeddingModel(qwenEmbeddingModel)
                // 添加元信息 metadata 文件名
                .textSegmentTransformer(textSegment ->
                        TextSegment.from(
                                textSegment.metadata().getString("file_name") + "\n" +  textSegment.text(),
                                textSegment.metadata()))
                .build();

        // 文档注入
        ingestor.ingest(documents);
        // 构建嵌入存储检索器
        EmbeddingStoreContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingModel(qwenEmbeddingModel)
                .embeddingStore(embeddingStore)
                .maxResults(5)
                .minScore(0.75) // 相关性得分 用来过滤文档片段
                .build();
        // 返回检索器
        return contentRetriever;
    }
}
