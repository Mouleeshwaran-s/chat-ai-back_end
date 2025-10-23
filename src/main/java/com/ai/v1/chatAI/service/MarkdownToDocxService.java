//package com.ai.v1.chatAI.service;
//
//import com.vladsch.flexmark.ast.*;
//import com.vladsch.flexmark.ext.tables.TablesExtension;
//import com.vladsch.flexmark.parser.Parser;
//import com.vladsch.flexmark.util.ast.Document;
//import com.vladsch.flexmark.util.ast.Node;
//import com.vladsch.flexmark.util.data.MutableDataSet;
//import org.apache.poi.xwpf.usermodel.*;
//import org.springframework.stereotype.Service;
//
//import java.io.FileOutputStream;
//import java.util.Arrays;
//
//import com.vladsch.flexmark.ast.*;
//import com.vladsch.flexmark.ext.tables.TablesExtension;
//import com.vladsch.flexmark.parser.Parser;
//import com.vladsch.flexmark.util.ast.Document;
//import org.apache.poi.xwpf.usermodel.*;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import reactor.core.publisher.Mono;
//import reactor.core.scheduler.Schedulers;
//
//import java.io.ByteArrayOutputStream;
//import java.util.Arrays;
//
//@RestController
//@RequestMapping("/api/docx")
//public class MarkdownReactiveController {
//
//    @PostMapping("/convert")
//    public Mono<ResponseEntity<byte[]>> convertMarkdownToDocx(@RequestBody String markdown) {
//        return Mono.fromCallable(() -> {
//            // 1️⃣ Parse Markdown with Flexmark
//            MutableDataSet options = new MutableDataSet();
//            options.set(Parser.EXTENSIONS, Arrays.asList(TablesExtension.create()));
//            Parser parser = Parser.builder(options).build();
//            Document doc = parser.parse(markdown);
//
//            // 2️⃣ Create DOCX with Apache POI
//            XWPFDocument wordDoc = new XWPFDocument();
//            for (Node node : doc.getChildren()) {
//                processNode(node, wordDoc);
//            }
//
//            // 3️⃣ Write to byte[]
//            ByteArrayOutputStream baos = new ByteArrayOutputStream();
//            wordDoc.write(baos);
//            wordDoc.close();
//
//            return ResponseEntity.ok()
//                    .header("Content-Disposition", "attachment; filename=markdown.docx")
//                    .header("Content-Type", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
//                    .body(baos.toByteArray());
//
//        }).subscribeOn(Schedulers.boundedElastic());
//    }
//
//    private void processNode(Node node, XWPFDocument doc) {
//        if (node instanceof Heading) {
//            Heading heading = (Heading) node;
//            XWPFParagraph p = doc.createParagraph();
//            p.setStyle("Heading" + heading.getLevel());
//            XWPFRun run = p.createRun();
//            run.setText(heading.getText().toString());
//            run.setBold(true);
//        }
//        else if (node instanceof Paragraph) {
//            XWPFParagraph p = doc.createParagraph();
//            XWPFRun run = p.createRun();
//            run.setText(node.getChars().toString().trim());
//        }
//        else if (node instanceof BulletList) {
//            for (Node child : node.getChildren()) {
//                if (child instanceof BulletListItem) {
//                    XWPFParagraph p = doc.createParagraph();
//                    p.setIndentationLeft(400);
//                    XWPFRun run = p.createRun();
//                    run.setText("• " + child.getChars().toString().trim());
//                }
//            }
//        }
//        else if (node instanceof OrderedList) {
//            int counter = 1;
//            for (Node child : node.getChildren()) {
//                if (child instanceof OrderedListItem) {
//                    XWPFParagraph p = doc.createParagraph();
//                    p.setIndentationLeft(400);
//                    XWPFRun run = p.createRun();
//                    run.setText(counter++ + ". " + child.getChars().toString().trim());
//                }
//            }
//        }
//        else if (node instanceof FencedCodeBlock) {
//            FencedCodeBlock codeBlock = (FencedCodeBlock) node;
//            XWPFParagraph p = doc.createParagraph();
//            XWPFRun run = p.createRun();
//            run.setFontFamily("Courier New");
//            run.setText(codeBlock.getContentChars().toString());
//        }
//        else if (node instanceof com.vladsch.flexmark.ext.tables.TableBlock) {
//            XWPFTable table = doc.createTable();
//            for (Node rowNode : node.getChildren()) {
//                if (rowNode instanceof com.vladsch.flexmark.ext.tables.TableHead
//                        || rowNode instanceof com.vladsch.flexmark.ext.tables.TableBody) {
//                    for (Node tr : rowNode.getChildren()) {
//                        XWPFTableRow row = table.createRow();
//                        int colIndex = 0;
//                        for (Node td : tr.getChildren()) {
//                            String text = td.getChars().toString().trim();
//                            if (row.getCell(colIndex) != null) {
//                                row.getCell(colIndex).setText(text);
//                            } else {
//                                row.addNewTableCell().setText(text);
//                            }
//                            colIndex++;
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
