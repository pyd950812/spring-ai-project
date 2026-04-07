// package com.example.controller;
//
// import com.example.service.KnowledgeService;
// import lombok.RequiredArgsConstructor;
// import org.springframework.ai.document.Document;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;
//
// import java.util.List;
// import java.util.Map;
//
// /**
//  * 知识库管理 REST 控制器
//  *
//  * <pre>
//  *  POST   /api/knowledge/import        批量导入知识文档
//  *  GET    /api/knowledge/search        相似度检索
//  *  DELETE /api/knowledge               删除指定文档
//  * </pre>
//  */
// @RestController
// @RequestMapping("/api/knowledge")
// @RequiredArgsConstructor
// public class KnowledgeController {
//
//     private final KnowledgeService knowledgeService;
//
//     /**
//      * 批量导入知识文档
//      * <p>
//      * 请求体示例：
//      * <pre>
//      * {
//      *   "texts": ["退货需在7天内申请", "订单查询请提供订单号"],
//      *   "metadata": {"category": "policy", "source": "FAQ"}
//      * }
//      * </pre>
//      */
//     @PostMapping("/import")
//     public ResponseEntity<Map<String, Object>> importDocuments(
//             @RequestBody Map<String, Object> body) {
//         @SuppressWarnings("unchecked")
//         List<String> texts = (List<String>) body.get("texts");
//         @SuppressWarnings("unchecked")
//         Map<String, Object> metadata = body.containsKey("metadata")
//                 ? (Map<String, Object>) body.get("metadata")
//                 : Map.of();
//
//         if (texts == null || texts.isEmpty()) {
//             return ResponseEntity.badRequest()
//                     .body(Map.of("error", "texts 不能为空"));
//         }
//
//         List<String> ids = knowledgeService.importDocuments(texts, metadata);
//         return ResponseEntity.ok(Map.of(
//                 "imported", ids.size(),
//                 "ids", ids
//         ));
//     }
//
//     /**
//      * 相似度检索
//      * <p>
//      * GET /api/knowledge/search?query=退货流程&topK=5&threshold=0.7
//      */
//     @GetMapping("/search")
//     public ResponseEntity<List<Map<String, Object>>> search(
//             @RequestParam String query,
//             @RequestParam(defaultValue = "5") int topK,
//             @RequestParam(defaultValue = "0.7") double threshold) {
//
//         List<Document> docs = knowledgeService.search(query, topK, threshold);
//         List<Map<String, Object>> result = docs.stream()
//                 .map(doc -> Map.<String, Object>of(
//                         "id", doc.getId(),
//                         "content", doc.getText(),
//                         "metadata", doc.getMetadata()
//                 ))
//                 .toList();
//         return ResponseEntity.ok(result);
//     }
//
//     /**
//      * 删除指定文档
//      * <p>
//      * 请求体示例：{"ids": ["id1", "id2"]}
//      */
//     @DeleteMapping
//     public ResponseEntity<Map<String, Object>> delete(
//             @RequestBody Map<String, List<String>> body) {
//         List<String> ids = body.get("ids");
//         if (ids == null || ids.isEmpty()) {
//             return ResponseEntity.badRequest()
//                     .body(Map.of("error", "ids 不能为空"));
//         }
//         knowledgeService.delete(ids);
//         return ResponseEntity.ok(Map.of("deleted", ids.size()));
//     }
// }