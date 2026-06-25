package com.lx.cross.common;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * PDF导出工具类
 */
public class PdfUtil {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Font FONT_TITLE;
    private static final Font FONT_HEADER;
    private static final Font FONT_NORMAL;

    static {
        try {
            BaseFont baseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            FONT_TITLE = new Font(baseFont, 18, Font.BOLD);
            FONT_HEADER = new Font(baseFont, 10, Font.BOLD);
            FONT_NORMAL = new Font(baseFont, 10, Font.NORMAL);
        } catch (Exception e) {
            throw new RuntimeException("PDF字体初始化失败", e);
        }
    }

    public static void exportPerformancePdf(List<java.util.Map<String, Object>> data, String title,
                                             HttpServletResponse response) throws Exception {
        Document doc = new Document(PageSize.A4.rotate(), 40, 40, 40, 40);
        String fileName = URLEncoder.encode(title + ".pdf", "UTF-8").replace("+", "%20");
        response.setContentType("application/pdf");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        try (OutputStream os = response.getOutputStream()) {
            PdfWriter.getInstance(doc, os);
            doc.open();

            // 标题
            Paragraph pTitle = new Paragraph("链信多平台智能系统 - " + title, FONT_TITLE);
            pTitle.setAlignment(Element.ALIGN_CENTER);
            pTitle.setSpacingAfter(20);
            doc.add(pTitle);

            // 生成时间
            Paragraph pTime = new Paragraph("导出时间: " + LocalDateTime.now().format(DT_FMT), FONT_NORMAL);
            pTime.setAlignment(Element.ALIGN_RIGHT);
            pTime.setSpacingAfter(15);
            doc.add(pTime);

            if (data != null && !data.isEmpty()) {
                String[] keys = data.get(0).keySet().toArray(new String[0]);
                PdfPTable table = new PdfPTable(keys.length);
                table.setWidthPercentage(100);
                table.setSpacingBefore(10);

                // 表头
                for (String key : keys) {
                    PdfPCell cell = new PdfPCell(new Phrase(key, FONT_HEADER));
                    cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setPadding(5);
                    table.addCell(cell);
                }

                // 数据行
                for (java.util.Map<String, Object> row : data) {
                    for (String key : keys) {
                        Object val = row.get(key);
                        String text = val != null ? val.toString() : "";
                        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_NORMAL));
                        cell.setPadding(4);
                        table.addCell(cell);
                    }
                }
                doc.add(table);
            } else {
                doc.add(new Paragraph("暂无数据", FONT_NORMAL));
            }

            // 页脚
            Paragraph footer = new Paragraph("链信科技 (c) " + LocalDate.now().getYear(), FONT_NORMAL);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(30);
            doc.add(footer);

            doc.close();
        }
    }
}
