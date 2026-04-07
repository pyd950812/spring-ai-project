// package com.example.service;
//
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.ai.document.Document;
// import org.springframework.ai.vectorstore.SearchRequest;
// import org.springframework.ai.vectorstore.VectorStore;
// import org.springframework.stereotype.Service;
//
// import java.util.List;
// import java.util.Map;
//
// /**
//  * 知识库服务
//  * <p>
//  * 封装向量库（Milvus）的增删查操作，用于支撑客服 RAG 场景：
//  * - 导入产品手册、常见问题、退换货政策等结构化知识
//  * - 用户提问时自动检索相关知识片段注入 prompt
//  */
// @Slf4j
// @Service
// @RequiredArgsConstructor
// public class KnowledgeService {
//
//     private final VectorStore vectorStore;
//
//     /**
//      * 批量导入知识文档
//      *
//      * @param texts    文本列表
//      * @param metadata 附加元数据（如 category、source 等）
//      * @return 写入的文档 ID 列表
//      */
//     public List<String> importDocuments(List<String> texts, Map<String, Object> metadata) {
//         List<Document> docs = texts.stream()
//                 .map(text -> new Document(text, metadata))
//                 .toList();
//         vectorStore.add(docs);
//         List<String> ids = docs.stream().map(Document::getId).toList();
//         log.info("导入知识文档 {} 条, ids={}", docs.size(), ids);
//         return ids;
//     }
//
//     /**
//      * 相似度搜索
//      *
//      * @param query  用户查询文本
//      * @param topK   返回最相关的 K 条
//      * @param threshold 相似度阈值（0~1）
//      * @return 相关文档列表
//      */
//     public List<Document> search(String query, int topK, double threshold) {
//         List<Document> results = vectorStore.similaritySearch(
//                 SearchRequest.builder()
//                         .query(query)
//                         .topK(topK)
//                         .similarityThreshold(threshold)
//                         .build()
//         );
//         log.debug("知识检索 query='{}' 命中 {} 条", query, results.size());
//         return results;
//     }
//
//     /**
//      * 删除指定 ID 的知识文档
//      */
//     public void delete(List<String> ids) {
//         vectorStore.delete(ids);
//         log.info("删除知识文档 ids={}", ids);
//     }
// }