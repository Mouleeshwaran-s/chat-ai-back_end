package com.ai.v1.chatAI.controller;

import com.ai.v1.chatAI.DTO.MarkDownDTO;
import com.vladsch.flexmark.ast.*;
import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.gfm.strikethrough.StrikethroughExtension;
import com.vladsch.flexmark.ext.tables.TableBlock;
import com.vladsch.flexmark.ext.tables.TableBody;
import com.vladsch.flexmark.ext.tables.TableHead;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.ast.Document;
import com.vladsch.flexmark.util.ast.Node;
import com.vladsch.flexmark.util.data.MutableDataSet;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTShd;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTRPr;

import java.io.*;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/feature")
// @CrossOrigin(origins = "http://localhost:4200")
public class FeatureController {

    @PostMapping("/convert")
    public Mono<ResponseEntity<byte[]>> convertMarkdownToDocx(@RequestBody MarkDownDTO input) {
        return Mono.fromCallable(() -> {
                    if (input == null || input.getInput() == null || input.getInput().trim().isEmpty()) {
                        throw new IllegalArgumentException("Input markdown content cannot be empty");
                    }

                    // 1) Parse Markdown (Flexmark with useful extensions)
                    MutableDataSet options = new MutableDataSet();
                    options.set(Parser.EXTENSIONS, Arrays.asList(
                            TablesExtension.create(),
                            StrikethroughExtension.create(),
                            AutolinkExtension.create()
                    ));
                    Parser parser = Parser.builder(options).build();
                    Document md = parser.parse(input.getInput());

                    // 2) Create DOCX and write content
                    byte[] docBytes;
                    try (XWPFDocument doc = new XWPFDocument();
                         ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                        // Document title (from first heading if present)
                        Node first = md.getFirstChild();
                        if (first instanceof Heading) {
                            wordTitleFromHeading(doc, (Heading) first);
                        }

                        // Numbering schemas for lists
                        NumberingIds numbering = createNumbering(doc);

                        // Walk block-level nodes
                        for (Node node = md.getFirstChild(); node != null; node = node.getNext()) {
                            System.out.println(node.toString());
                            processBlockNode(doc, node, numbering, 0);
                        }

                        doc.write(baos);
                        docBytes = baos.toByteArray();
                    }

                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION,
                                    "attachment; filename=\"markdown-" + System.currentTimeMillis() + ".docx\"")
                            .header(HttpHeaders.CONTENT_TYPE,
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                            .body(docBytes);

                }).subscribeOn(Schedulers.boundedElastic())
                .onErrorMap(err -> new RuntimeException("Conversion failed", err));
    }

    /** ===================== Core Processing ===================== */

    private void processBlockNode(XWPFDocument doc, Node node, NumberingIds numbering, int listLevel) {
        if (node instanceof Heading) {
            writeHeading(doc, (Heading) node);
        } else if (node instanceof Paragraph) {
            writeParagraph(doc, (Paragraph) node);
        } else if (node instanceof BulletList) {
            writeList(doc, (BulletList) node, numbering.bulletNumId, listLevel);
        } else if (node instanceof OrderedList) {
            writeList(doc, (OrderedList) node, numbering.decimalNumId, listLevel);
        } else if (node instanceof FencedCodeBlock) {
            writeFencedCodeBlock(doc, (FencedCodeBlock) node);
        } else if (node instanceof BlockQuote) {
            writeBlockQuote(doc, (BlockQuote) node);
        } else if (node instanceof ThematicBreak) {
            writeHorizontalRule(doc);
        } else if (node instanceof TableBlock) {
            writeTable(doc, (TableBlock) node);
        }
        // Ignored blocks can be added here if needed
    }

    /** ===================== Headings ===================== */

    private void writeHeading(XWPFDocument doc, Heading heading) {
        XWPFParagraph p = doc.createParagraph();
        switch (heading.getLevel()) {
            case 1: p.setStyle("Heading1"); break;
            case 2: p.setStyle("Heading2"); break;
            case 3: p.setStyle("Heading3"); break;
            case 4: p.setStyle("Heading4"); break;
            case 5: p.setStyle("Heading5"); break;
            default: p.setStyle("Heading6"); break;
        }
        XWPFRun r = p.createRun();
        r.setBold(true);
        writeInlineNodes(heading.getFirstChild(), p);
    }

    private void wordTitleFromHeading(XWPFDocument doc, Heading heading) {
        StringBuilder sb = new StringBuilder();
        collectText(sb, heading.getFirstChild());
        if (sb.length() > 0) {
            doc.getProperties().getCoreProperties().setTitle(sb.toString());
        }
    }

    /** ===================== Paragraphs & Inline ===================== */

    private void writeParagraph(XWPFDocument doc, Paragraph paraNode) {
        // Skip empty paragraphs (only whitespace)
        StringBuilder probe = new StringBuilder();
        collectTextPreserveBreaks(probe, paraNode.getFirstChild());
        if (probe.toString().trim().isEmpty()) return;

        XWPFParagraph p = doc.createParagraph();
        writeInlineNodes(paraNode.getFirstChild(), p);
    }

    private void writeInlineNodes(Node firstChild, XWPFParagraph p) {
        for (Node n = firstChild; n != null; n = n.getNext()) {
            if (n instanceof Text) {
                XWPFRun r = p.createRun();
                r.setText(((Text) n).getChars().toString());
            } else if (n instanceof Emphasis) {
                XWPFRun r = p.createRun();
                r.setItalic(true);
                writeTextOnly(r, (Emphasis) n);
            } else if (n instanceof StrongEmphasis) {
                XWPFRun r = p.createRun();
                r.setBold(true);
                writeTextOnly(r, (StrongEmphasis) n);
            } else if (n instanceof com.vladsch.flexmark.ext.gfm.strikethrough.Strikethrough) {
                XWPFRun r = p.createRun();
                r.setStrikeThrough(true);
                writeTextOnly(r, n);
            } else if (n instanceof Code) {
                XWPFParagraph codeParagraph = p.getDocument().createParagraph();
                XWPFRun r = codeParagraph.createRun();
                r.setFontFamily("Courier New");
                r.setText(((Code) n).getText().toString());

                CTShd shd = getOrCreateParagraphShading(codeParagraph);
                shd.setVal(STShd.CLEAR);
                shd.setFill("EFEFEF");
            }
            else if (n instanceof Link) {
                Link link = (Link) n;
                String url = link.getUrl().toString();
                String linkText = extractText(link);
                XWPFHyperlinkRun hr = p.createHyperlinkRun(url);
                hr.setUnderline(UnderlinePatterns.SINGLE);
                hr.setColor("0563C1");
                hr.setText(linkText.isEmpty() ? url : linkText);
            } else if (n instanceof HardLineBreak) {
                XWPFRun r = p.createRun();
                r.addBreak();
            } else if (n instanceof SoftLineBreak) {
                XWPFRun r = p.createRun();
                r.setText(" ");
            } else if (n instanceof Image) {
                insertImage(p, (Image) n);
            } else {
                // Recursively process unknown inline containers
                if (n.getFirstChild() != null) {
                    writeInlineNodes(n.getFirstChild(), p);
                }
            }
        }
    }

    private void writeTextOnly(XWPFRun run, Node container) {
        String text = extractText(container);
        if (!text.isEmpty()) run.setText(text);
    }

    private String extractText(Node container) {
        StringBuilder sb = new StringBuilder();
        collectText(sb, container.getFirstChild());
        return sb.toString();
    }

    private void collectText(StringBuilder sb, Node child) {
        for (Node n = child; n != null; n = n.getNext()) {
            if (n instanceof Text) {
                sb.append(((Text) n).getChars().toString());
            } else if (n instanceof Code) {
                sb.append(((Code) n).getText().toString());
            } else if (n instanceof SoftLineBreak) {
                sb.append(' ');
            } else if (n instanceof HardLineBreak) {
                sb.append('\n');
            } else {
                if (n.getFirstChild() != null) collectText(sb, n.getFirstChild());
            }
        }
    }

    private void collectTextPreserveBreaks(StringBuilder sb, Node child) {
        collectText(sb, child); // same as above; keeps \n for hard breaks
    }

    /** ===================== Lists (bulleted & ordered) ===================== */

    private void writeList(XWPFDocument doc, ListBlock list, BigInteger numId, int level) {
        for (Node li = list.getFirstChild(); li != null; li = li.getNext()) {
            if (!(li instanceof ListItem)) continue;
            ListItem item = (ListItem) li;

            // A list item can contain multiple block nodes (paragraphs, nested lists, etc.)
            Node block = item.getFirstChild();
            boolean firstPara = true;

            while (block != null) {
                if (block instanceof Paragraph) {
                    XWPFParagraph p = doc.createParagraph();
                    p.setNumID(numId);
                    p.setNumILvl(BigInteger.valueOf(level));
                    writeInlineNodes(block.getFirstChild(), p);
                    firstPara = false;
                } else if (block instanceof BulletList) {
                    writeList(doc, (BulletList) block, numIdForBullet(doc), level + 1);
                } else if (block instanceof OrderedList) {
                    writeList(doc, (OrderedList) block, numIdForDecimal(doc), level + 1);
                } else if (block instanceof FencedCodeBlock) {
                    // Code block inside list: still part of list flow, but no numbering.
                    writeFencedCodeBlock(doc, (FencedCodeBlock) block);
                } else if (block instanceof BlockQuote) {
                    writeBlockQuote(doc, (BlockQuote) block);
                } else if (block instanceof TableBlock) {
                    writeTable(doc, (TableBlock) block);
                } else if (block instanceof ThematicBreak) {
                    writeHorizontalRule(doc);
                } else if (block instanceof Heading) {
                    writeHeading(doc, (Heading) block);
                }
                block = block.getNext();
            }
        }
    }

    /** Use existing numbering if available; create on-demand for nested calls. */
    private BigInteger numIdForBullet(XWPFDocument doc) {
        return ensureNumbering(doc, true);
    }

    private BigInteger numIdForDecimal(XWPFDocument doc) {
        return ensureNumbering(doc, false);
    }

    private BigInteger ensureNumbering(XWPFDocument doc, boolean bullet) {
        XWPFNumbering numbering = doc.getNumbering();
        if (numbering == null) numbering = doc.createNumbering();

        // Try to reuse an existing abstract numbering matching type
        // For brevity, always create (safe and deterministic)
        CTAbstractNum cta = CTAbstractNum.Factory.newInstance();
        cta.setAbstractNumId(BigInteger.valueOf((long) (Math.random() * 100000)));

        for (int i = 0; i < 9; i++) {
            CTLvl lvl = cta.addNewLvl();
            lvl.setIlvl(BigInteger.valueOf(i));
            lvl.addNewStart().setVal(BigInteger.ONE);
            lvl.addNewNumFmt().setVal(bullet ? STNumberFormat.BULLET : STNumberFormat.DECIMAL);
            lvl.addNewLvlText().setVal(bullet ? "•" : "%" + (i + 1) + ".");
            CTInd ind = lvl.addNewPPr().addNewInd();
            ind.setLeft(BigInteger.valueOf(720L * (i + 1))); // 0.5" per level
        }

        XWPFAbstractNum abs = new XWPFAbstractNum(cta);
        BigInteger absId = numbering.addAbstractNum(abs);
        return numbering.addNum(absId);
    }

    /** ===================== Code Blocks ===================== */

    private void writeFencedCodeBlock(XWPFDocument doc, FencedCodeBlock block) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(120);
        p.setSpacingAfter(120);

        XWPFRun r = p.createRun();
        r.setFontFamily("Courier New");
        r.setFontSize(10);

        // paragraph shading for code block
        CTShd shd = getOrCreateParagraphShading(p);
        shd.setVal(STShd.CLEAR);
        shd.setFill("EFEFEF");

        String code = block.getContentChars().toString();
        try (BufferedReader br = new BufferedReader(new StringReader(code))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (!first) r.addBreak();
                r.setText(line);
                first = false;
            }
        } catch (IOException ignored) { }
    }

    /** ===================== Block Quotes ===================== */

    private void writeBlockQuote(XWPFDocument doc, BlockQuote quote) {
        // Render each child paragraph/table/etc with a left border and indent
        for (Node n = quote.getFirstChild(); n != null; n = n.getNext()) {
            XWPFParagraph p = doc.createParagraph();
            p.setIndentationLeft(720); // 0.5"
            p.setBorderLeft(Borders.SINGLE); // <-- FIX: use Borders, not XWPFBorders

            XWPFRun r = p.createRun();
            r.setItalic(true);

            if (n instanceof Paragraph) {
                writeInlineNodes(n.getFirstChild(), p);
            } else if (n instanceof Text) {
                r.setText(((Text) n).getChars().toString());
            } else {
                // For nested content, we can capture text fallback
                String text = extractText(n);
                if (!text.isEmpty()) r.setText(text);
            }
        }
    }

    /** ===================== Horizontal Rule ===================== */

    private void writeHorizontalRule(XWPFDocument doc) {
        XWPFParagraph p = doc.createParagraph();
        p.setBorderBottom(Borders.SINGLE);
        p.setSpacingAfter(160);
    }

    /** ===================== Tables ===================== */

    private void writeTable(XWPFDocument doc, TableBlock tableBlock) {
        XWPFTable table = doc.createTable();

        // Make table full width
        CTTblPr pr = table.getCTTbl().getTblPr() == null ? table.getCTTbl().addNewTblPr() : table.getCTTbl().getTblPr();
        CTTblWidth w = pr.isSetTblW() ? pr.getTblW() : pr.addNewTblW();
        w.setType(STTblWidth.PCT);
        w.setW(BigInteger.valueOf(5000)); // 100%

        // Add borders
        CTTblBorders borders = pr.isSetTblBorders() ? pr.getTblBorders() : pr.addNewTblBorders();
        for (CTBorder b : new CTBorder[]{borders.addNewTop(), borders.addNewBottom(), borders.addNewLeft(),
                borders.addNewRight(), borders.addNewInsideH(), borders.addNewInsideV()}) {
            b.setVal(STBorder.SINGLE);
            b.setSz(BigInteger.valueOf(4));
            b.setColor("000000");
        }

        boolean headerProcessed = false;

        for (Node section = tableBlock.getFirstChild(); section != null; section = section.getNext()) {
            if (section instanceof TableHead || section instanceof TableBody) {
                for (Node row = section.getFirstChild(); row != null; row = row.getNext()) {
                    if (!(row instanceof com.vladsch.flexmark.ext.tables.TableRow)) continue;

                    XWPFTableRow tr;
                    if (table.getNumberOfRows() == 1 && table.getRow(0).getCell(0).getText().isEmpty()) {
                        tr = table.getRow(0);
                    } else {
                        tr = table.createRow();
                    }

                    int colIdx = 0;
                    for (Node cell = row.getFirstChild(); cell != null; cell = cell.getNext()) {
                        if (!(cell instanceof com.vladsch.flexmark.ext.tables.TableCell)) continue;

                        XWPFTableCell tc;
                        if (colIdx == 0 && tr.getTableCells().size() == 1 && tr.getCell(0).getText().isEmpty()) {
                            tc = tr.getCell(0);
                        } else {
                            tc = tr.addNewTableCell();
                        }

                        // Clear default paragraph and add formatted one
                        tc.removeParagraph(0);
                        XWPFParagraph p = tc.addParagraph();

                        if (!headerProcessed && section instanceof TableHead) {
                            XWPFRun r = p.createRun();
                            r.setBold(true);
                            writeInlineNodes(cell.getFirstChild(), p);

                            // header shading (paragraph-level)
                            CTShd shd = getOrCreateParagraphShading(p);
                            shd.setVal(STShd.CLEAR);
                            shd.setFill("F2F2F2");  // light gray
                        } else {
                            writeInlineNodes(cell.getFirstChild(), p);
                        }

                        colIdx++;
                    }

                    if (section instanceof TableHead) headerProcessed = true;
                }
            }
        }
    }

    /** ===================== Images ===================== */

    private void insertImage(XWPFParagraph paragraph, Image img) {
        // Only handle http/https URLs here
        String url = img.getUrl().toString();
        if (!(url.startsWith("http://") || url.startsWith("https://"))) {
            // Fallback to alt text if present
            String alt = img.getText().toString();
            if (alt != null && !alt.isEmpty()) {
                XWPFRun r = paragraph.createRun();
                r.setText("[" + alt + "]");
            }
            return;
        }

        try (InputStream in = openHttpStream(url)) {
            // Guess picture type from extension
            int pictureType = pictureTypeFromUrl(url);
            XWPFRun r = paragraph.createRun();
            // Default: 400px wide, auto height (approx)
            int width = Units.toEMU(400);
            int height = Units.toEMU(0); // 0 lets Word auto-scale by DPI; if not, set a sensible height
            r.addPicture(in, pictureType, url, width, height);
        } catch (Exception e) {
            // On failure, print the URL as a link text
            XWPFHyperlinkRun hr = paragraph.createHyperlinkRun(url);
            hr.setText(url);
            hr.setUnderline(UnderlinePatterns.SINGLE);
            hr.setColor("0563C1");
        }
    }

    private InputStream openHttpStream(String src) throws IOException {
        URL u = new URL(src);
        HttpURLConnection conn = (HttpURLConnection) u.openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("User-Agent", "Markdown-Docx-Converter");
        conn.connect();
        if (conn.getResponseCode() >= 200 && conn.getResponseCode() < 300) {
            return conn.getInputStream();
        }
        throw new IOException("HTTP " + conn.getResponseCode());
    }

    private int pictureTypeFromUrl(String url) {
        String lower = url.toLowerCase();
        if (lower.endsWith(".png")) return XWPFDocument.PICTURE_TYPE_PNG;
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return XWPFDocument.PICTURE_TYPE_JPEG;
        if (lower.endsWith(".gif")) return XWPFDocument.PICTURE_TYPE_GIF;
        if (lower.endsWith(".bmp")) return XWPFDocument.PICTURE_TYPE_BMP;
        if (lower.endsWith(".wmf")) return XWPFDocument.PICTURE_TYPE_WMF;
        if (lower.endsWith(".emf")) return XWPFDocument.PICTURE_TYPE_EMF;
        return XWPFDocument.PICTURE_TYPE_PNG; // fallback
    }

    /** ===================== Numbering Helpers ===================== */

    private static class NumberingIds {
        final BigInteger bulletNumId;
        final BigInteger decimalNumId;
        NumberingIds(BigInteger bullet, BigInteger decimal) {
            this.bulletNumId = bullet; this.decimalNumId = decimal;
        }
    }

    private NumberingIds createNumbering(XWPFDocument doc) {
        BigInteger bullet = ensureNumbering(doc, true);
        BigInteger decimal = ensureNumbering(doc, false);
        return new NumberingIds(bullet, decimal);
    }

    /** ===================== Shading Helper ===================== */
    private CTShd getOrCreateParagraphShading(XWPFParagraph paragraph) {
        CTPPr ppr = paragraph.getCTP().isSetPPr() ? paragraph.getCTP().getPPr() : paragraph.getCTP().addNewPPr();
        return ppr.isSetShd() ? ppr.getShd() : ppr.addNewShd();
    }
}
