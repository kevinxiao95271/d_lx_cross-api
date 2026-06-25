package com.lx.cross.module.ocr.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.lx.cross.module.ocr.entity.OcrResult;
import com.lx.cross.module.ocr.entity.OcrTask;
import com.lx.cross.module.ocr.mapper.OcrResultMapper;
import com.lx.cross.module.ocr.mapper.OcrTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URL;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class OcrService {

    private final OcrTaskMapper taskMapper;
    private final OcrResultMapper resultMapper;

    private static final Pattern ID_NAME_PATTERN = Pattern.compile("姓名\\s*([\\u4e00-\\u9fa5]{2,4})");
    private static final Pattern ID_NO_PATTERN = Pattern.compile("公民身份号码\\s*(\\d{17}[\\dXx])");
    private static final Pattern ID_GENDER_PATTERN = Pattern.compile("性别\\s*(男|女)");
    private static final Pattern ID_NATION_PATTERN = Pattern.compile("民族\\s*([\\u4e00-\\u9fa5]+)");
    private static final Pattern ID_ADDRESS_PATTERN = Pattern.compile("住址\\s*(.+)");
    private static final Pattern ID_BIRTH_PATTERN = Pattern.compile("出生\\s*(\\d{4}年\\d{1,2}月\\d{1,2}日)");
    private static final Pattern BIZ_NAME_PATTERN = Pattern.compile("名称\\s*(.+)");
    private static final Pattern BIZ_NO_PATTERN = Pattern.compile("统一社会信用代码\\s*([A-Z0-9]{18})");
    private static final Pattern BIZ_LEGAL_PATTERN = Pattern.compile("法定代表人\\s*([\\u4e00-\\u9fa5]{2,4})");
    private static final Pattern BIZ_ADDR_PATTERN = Pattern.compile("住所\\s*(.+)");
    private static final Pattern BIZ_CAPITAL_PATTERN = Pattern.compile("注册资本\\s*(.+)");
    private static final Pattern BIZ_SCOPE_PATTERN = Pattern.compile("经营范围\\s*([\\s\\S]+?)(?=登记机关|$)");

    public Map<String, Object> recognizeFromUrl(String imageUrl, String ocrType) {
        ITesseract tesseract = new Tesseract();
        tesseract.setLanguage("chi_sim+eng");
        tesseract.setPageSegMode(3);
        try {
            URL url = new URL(imageUrl);
            try (InputStream is = url.openStream()) {
                BufferedImage img = ImageIO.read(is);
                if (img == null) throw new RuntimeException("无法解析图片: " + imageUrl);
                String text = tesseract.doOCR(img);
                return parseOcrResult(text, ocrType);
            }
        } catch (TesseractException e) {
            log.error("Tesseract OCR failed", e);
            throw new RuntimeException("OCR识别失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("OCR image load failed", e);
            throw new RuntimeException("图片加载失败: " + e.getMessage());
        }
    }

    public Map<String, Object> recognizeFromBytes(byte[] imageBytes, String ocrType) {
        ITesseract tesseract = new Tesseract();
        tesseract.setLanguage("chi_sim+eng");
        tesseract.setPageSegMode(3);
        try {
            BufferedImage img = ImageIO.read(new java.io.ByteArrayInputStream(imageBytes));
            if (img == null) throw new RuntimeException("无法解析图片");
            String text = tesseract.doOCR(img);
            return parseOcrResult(text, ocrType);
        } catch (TesseractException e) {
            log.error("Tesseract OCR failed", e);
            throw new RuntimeException("OCR识别失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("OCR image load failed", e);
            throw new RuntimeException("图片处理失败: " + e.getMessage());
        }
    }

    @Async
    public void recognizeAsync(Long taskId, String imageUrl, String ocrType) {
        OcrTask task = new OcrTask();
        task.setId(taskId);
        long start = System.currentTimeMillis();
        try {
            Map<String, Object> parsed = recognizeFromUrl(imageUrl, ocrType);
            task.setStatus(1);
            task.setOriginalText((String) parsed.get("rawText"));
            task.setParsedJson(JSONUtil.toJsonStr(parsed.get("fields")));
            task.setCostTime(System.currentTimeMillis() - start);
            taskMapper.updateById(task);

            @SuppressWarnings("unchecked")
            List<Map<String, String>> fields = (List<Map<String, String>>) parsed.get("fields");
            if (fields != null) {
                for (Map<String, String> f : fields) {
                    OcrResult r = new OcrResult();
                    r.setTaskId(taskId);
                    r.setFieldName(f.get("name"));
                    r.setFieldLabel(f.get("label"));
                    r.setFieldValue(f.get("value"));
                    r.setConfidence(f.containsKey("confidence") ? Double.parseDouble(f.get("confidence")) : 0.85);
                    resultMapper.insert(r);
                }
            }
        } catch (Exception e) {
            log.error("Async OCR failed taskId={}", taskId, e);
            task.setStatus(2);
            task.setFailReason(e.getMessage() != null ? e.getMessage().substring(0, Math.min(e.getMessage().length(), 255)) : "unknown");
            task.setCostTime(System.currentTimeMillis() - start);
            taskMapper.updateById(task);
        }
    }

    private Map<String, Object> parseOcrResult(String rawText, String ocrType) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("rawText", rawText);
        List<Map<String, String>> fields = new ArrayList<>();

        String cleaned = rawText.replaceAll("\\s+", "").replaceAll("[○〇]", "");

        if ("ID_CARD".equals(ocrType)) {
            fields.add(matchField("name", "姓名", cleaned, ID_NAME_PATTERN));
            fields.add(matchField("idNo", "身份证号", cleaned, ID_NO_PATTERN));
            fields.add(matchField("gender", "性别", cleaned, ID_GENDER_PATTERN));
            fields.add(matchField("nation", "民族", cleaned, ID_NATION_PATTERN));
            fields.add(matchField("birth", "出生日期", cleaned, ID_BIRTH_PATTERN));
            fields.add(matchField("address", "住址", cleaned, ID_ADDRESS_PATTERN));
        } else if ("BIZ_LICENSE".equals(ocrType)) {
            fields.add(matchField("companyName", "公司名称", cleaned, BIZ_NAME_PATTERN));
            fields.add(matchField("creditCode", "统一社会信用代码", cleaned, BIZ_NO_PATTERN));
            fields.add(matchField("legalPerson", "法定代表人", cleaned, BIZ_LEGAL_PATTERN));
            fields.add(matchField("address", "住所", cleaned, BIZ_ADDR_PATTERN));
            fields.add(matchField("capital", "注册资本", cleaned, BIZ_CAPITAL_PATTERN));
            fields.add(matchField("scope", "经营范围", cleaned, BIZ_SCOPE_PATTERN));
        } else {
            fields.add(matchField("fullText", "全文", cleaned, Pattern.compile("(.+)", Pattern.DOTALL)));
        }

        result.put("fields", fields);
        result.put("fieldCount", fields.size());
        return result;
    }

    private Map<String, String> matchField(String name, String label, String text, Pattern pattern) {
        Map<String, String> field = new LinkedHashMap<>();
        field.put("name", name);
        field.put("label", label);
        try {
            Matcher m = pattern.matcher(text);
            if (m.find()) {
                field.put("value", m.group(1).trim());
                field.put("confidence", "0.85");
            } else {
                field.put("value", "");
                field.put("confidence", "0.0");
            }
        } catch (Exception e) {
            field.put("value", "");
            field.put("confidence", "0.0");
        }
        return field;
    }
}
