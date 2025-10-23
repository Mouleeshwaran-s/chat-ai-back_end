package com.ai.v1.chatAI.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.http.codec.multipart.FilePart;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final VectorStore vectorStore;
    private final EmbeddingModel embeddingModel;

    @Autowired
    public RagService(VectorStore vectorStore,
            @Qualifier("vertexAiEmbeddingModel") EmbeddingModel embeddingModel) {
        this.vectorStore = vectorStore;
        this.embeddingModel = embeddingModel;
    }

    // --- Process uploaded doc ---
//    public Mono<ResponseEntity<Map<String, Object>>> processAndStore(FilePart filePart) {
//        return Mono.fromCallable(() -> Files.createTempFile("upload-", "-" + filePart.filename()))
//                .flatMap(tempPath -> filePart.transferTo(tempPath)
//                        .then(Mono.fromCallable(() -> {
//                            try {
//                                // 1. Extract text
//                                String text = extractText(tempPath.toFile());
//
//                                // 2. Chunk text
//                                Map<String, Integer> chunks = chunkText(text, 100);
//
//                                List<Document> docs = new ArrayList<>();
//
//                                // 3. For each chunk → generate embeddings
//                                for (Map.Entry<String, Integer> entry : chunks.entrySet()) {
//                                    String chunk = entry.getKey();
//                                    Integer partNumber = entry.getValue();
//                                    // EmbeddingResponse embeddingResponse = embeddingModel
//                                    // .embedForResponse(List.of(chunk));
//                                    // float[] embeddingArray = embeddingResponse.getResult().getOutput();
//                                    // // Take embedding vector
//                                    // List<Double> embeddingVector = new ArrayList<>(embeddingArray.length);
//                                    // for (float f : embeddingArray) {
//                                    // embeddingVector.add((double) f);
//                                    // }
//                                    // Build Document with metadata (add embedding as metadata)
//                                    Document doc = Document.builder()
//                                            .text(chunk)
//                                            .metadata("filename", filePart.filename())
//                                            .metadata("part", partNumber.toString())
//                                            // .metadata("embedding", embeddingVector) // optional: store in metadata
//                                            .build();
//
//                                    docs.add(doc);
//                                }
//
//                                // 4. Store in Vector DB (embeddings included)
//                                vectorStore.add(docs);
//
//                                // 5. Build response
//                                Map<String, Object> response = new HashMap<>();
//                                response.put("status", "success");
//                                response.put("filename", filePart.filename());
//                                response.put("chunks", chunks.size());
//
//                                return ResponseEntity.ok(response);
//
//                            } finally {
//                                try {
//                                    Files.deleteIfExists(tempPath);
//                                } catch (Exception ignored) {
//                                }
//                            }
//                        })))
//                .subscribeOn(Schedulers.boundedElastic());
//    }

    public Mono<ResponseEntity<Map<String, Object>>> processAndStore(FilePart filePart) {
        return Mono.fromCallable(() -> Files.createTempFile("upload-", "-" + filePart.filename()))
                .flatMap(tempPath -> filePart.transferTo(tempPath)
                        .then(Mono.fromCallable(() -> {
                            try {
                                // 1. Extract text
                                String text = extractText(tempPath.toFile());
                                // Structured chunking (heading-based)
                                List<Map<String, String>> structuredChunks = structuredChunking(text);
                                // 2. Chunk text
                                Map<String, Integer> chunks = chunkText(text, 100);

                                List<Document> docs = new ArrayList<>();

                                // 3. For each chunk → generate embeddings
                                for (Map.Entry<String, Integer> entry : chunks.entrySet()) {
                                    String chunk = entry.getKey();
                                    Integer partNumber = entry.getValue();
                                    // Build Document with metadata (add embedding as metadata)
                                    Document doc = Document.builder()
                                            .text(chunk)
                                            .metadata("filename", filePart.filename())
                                            .metadata("part", partNumber.toString())
                                            .build();

                                    docs.add(doc);
                                }

                                // 4. Store in Vector DB (embeddings included)
                                vectorStore.add(docs);

                                // 5. Build response
                                Map<String, Object> response = new HashMap<>();
                                response.put("status", "success");
                                response.put("filename", filePart.filename());
                                response.put("chunks", chunks.size());
                                response.put("text", text);
                                response.put("docs", docs);
                                response.put("structured_chunks", structuredChunks);

                                return ResponseEntity.ok(response);

                            } finally {
                                try {
                                    Files.deleteIfExists(tempPath);
                                } catch (Exception ignored) {
                                }
                            }
                        })))
                .subscribeOn(Schedulers.boundedElastic());
    }

    // --- Search ---
    public Mono<List<Map<String, Object>>> search(String query, int topK) {
        return Mono.fromCallable(() -> vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .build()))
                .subscribeOn(Schedulers.boundedElastic())
                .map(list -> list.stream()
                        .map(doc -> Map.of(
                                "content", doc.getText(),
                                "metadata", doc.getMetadata()))
                        .toList());
    }

    // --- Utilities ---
    private String extractText(java.io.File file) throws IOException {
        String filename = file.getName().toLowerCase();
        if (filename.endsWith(".pdf")) {
            try (PDDocument pdf = PDDocument.load(new FileInputStream(file))) {
                return new PDFTextStripper().getText(pdf);
            }
        } else if (filename.endsWith(".docx")) {
            try (XWPFDocument doc = new XWPFDocument(new FileInputStream(file))) {
                return doc.getParagraphs().stream()
                        .map(XWPFParagraph::getText)
                        .collect(Collectors.joining("\n"));
            }
        } else {
            throw new IllegalArgumentException("Unsupported file type: " + filename);
        }
    }

    private Map<String, Integer> chunkText(String text, int chunkSize) {
        String[] words = text.split("\\s+");
        Map<String, Integer> chunks = new HashMap<>();
        // chunk & part number
        for (int i = 0; i < words.length; i += chunkSize) {
            int end = Math.min(i + chunkSize, words.length);
            String chunk = String.join(" ", Arrays.copyOfRange(words, i, end));
            chunks.put(chunk, i / chunkSize);
        }
        return chunks;
    }
    private List<Map<String, String>> structuredChunking(String text) {
        List<Map<String, String>> chunks = new ArrayList<>();

        // Regex: matches lines like "1. Purpose" or "5.2 Detailed Steps"
        // Updated to handle potential whitespace/newlines between number and heading
        Pattern headingPattern = Pattern.compile("^(\\d+(?:\\.\\d+)*)\\s*\\.\\s+([A-Za-z].*?)$", Pattern.MULTILINE);
        Matcher matcher = headingPattern.matcher(text);

        List<int[]> positions = new ArrayList<>();
        while (matcher.find()) {
            positions.add(new int[]{matcher.start(), matcher.end()});
        }

        for (int i = 0; i < positions.size(); i++) {
            int start = positions.get(i)[0];
            int end = (i + 1 < positions.size()) ? positions.get(i + 1)[0] : text.length();

            String sectionBlock = text.substring(start, end).trim();
            Matcher m = headingPattern.matcher(sectionBlock);

            if (m.find()) {
                String sectionNumber = m.group(1);
                String sectionHeading = m.group(2);
                String sectionText = sectionBlock.substring(m.end()).trim();

                // If section text is very large, split into parts
                int maxWords = 150;
                String[] words = sectionText.split("\\s+");
                int part = 1;

                for (int w = 0; w < words.length; w += maxWords) {
                    int subEnd = Math.min(w + maxWords, words.length);
                    String chunkText = String.join(" ", Arrays.copyOfRange(words, w, subEnd));

                    Map<String, String> chunk = new HashMap<>();
                    chunk.put("section_heading", sectionHeading);
                    chunk.put("section_text", chunkText);
                    chunk.put("section_number", sectionNumber);
                    chunk.put("part_number", String.valueOf(part++));

                    chunks.add(chunk);
                }
            }
        }
        return chunks;
    }

}
