package com.lx.cross.common;

import com.lx.cross.module.business.entity.BizContract;
import com.lx.cross.module.business.entity.BizPerformance;
import com.lx.cross.module.business.entity.BizPersonnel;
import com.lx.cross.module.business.entity.BizPersonnelPortrait;
import com.lx.cross.module.member.entity.MemberConsumption;
import com.lx.cross.module.member.entity.MemberPackage;
import com.lx.cross.module.member.entity.UserMember;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Excel导出工具类
 * 支持人员、业绩、画像、合同、会员等模块的数据导出
 */
public class ExcelUtil {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter D_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void exportPersonnel(List<BizPersonnel> list, HttpServletResponse response) throws IOException {
        String[] headers = {"ID", "姓名", "工号", "部门", "职位", "手机号", "邮箱", "入职日期", "状态"};
        String[] fields = {"id", "name", "employeeNo", "department", "position", "phone", "email", "joinDate", "status"};
        exportGeneric("人员管理数据", headers, fields, list, response);
    }

    public static void exportPerformance(List<BizPerformance> list, HttpServletResponse response) throws IOException {
        String[] headers = {"ID", "用户ID", "人员ID", "金额", "业绩日期", "分类", "来源", "描述", "状态"};
        String[] fields = {"id", "userId", "personnelId", "amount", "performanceDate", "category", "source", "description", "status"};
        exportGeneric("业绩管理数据", headers, fields, list, response);
    }

    public static void exportContract(List<BizContract> list, HttpServletResponse response) throws IOException {
        String[] headers = {"ID", "合同编号", "合同名称", "合同类型", "甲方", "乙方", "金额", "签订日期", "开始日期", "结束日期", "状态", "审批级别", "当前级别"};
        String[] fields = {"id", "contractNo", "contractName", "contractType", "partyA", "partyB", "amount", "signDate", "startDate", "endDate", "status", "approvalLevel", "currentLevel"};
        exportGeneric("合同管理数据", headers, fields, list, response);
    }

    public static void exportMemberPackages(List<MemberPackage> list, HttpServletResponse response) throws IOException {
        String[] headers = {"ID", "套餐名称", "套餐级别", "价格", "时长(天)", "存储限制", "最大用户数", "状态"};
        String[] fields = {"id", "packageName", "packageLevel", "price", "durationDays", "storageLimit", "maxUsers", "status"};
        exportGeneric("会员套餐数据", headers, fields, list, response);
    }

    public static void exportUserMembers(List<UserMember> list, HttpServletResponse response) throws IOException {
        String[] headers = {"ID", "用户ID", "套餐ID", "开始时间", "过期时间", "状态", "自动续费"};
        String[] fields = {"id", "userId", "packageId", "startTime", "expireTime", "status", "autoRenew"};
        exportGeneric("用户会员数据", headers, fields, list, response);
    }

    public static void exportConsumptions(List<MemberConsumption> list, HttpServletResponse response) throws IOException {
        String[] headers = {"ID", "用户ID", "套餐ID", "金额", "支付方式", "交易号", "状态"};
        String[] fields = {"id", "userId", "packageId", "amount", "paymentMethod", "tradeNo", "status"};
        exportGeneric("消费记录数据", headers, fields, list, response);
    }

    @SuppressWarnings("rawtypes")
    private static void exportGeneric(String sheetName, String[] headers, String[] fields, List list, HttpServletResponse response) throws IOException {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet(sheetName);

        // Header style
        CellStyle headerStyle = wb.createCellStyle();
        Font headerFont = wb.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // Data style
        CellStyle dataStyle = wb.createCellStyle();
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        // Header row
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Data rows
        for (int i = 0; i < list.size(); i++) {
            Row row = sheet.createRow(i + 1);
            Object obj = list.get(i);
            for (int j = 0; j < fields.length; j++) {
                Cell cell = row.createCell(j);
                cell.setCellStyle(dataStyle);
                try {
                    Field field = findField(obj.getClass(), fields[j]);
                    if (field != null) {
                        field.setAccessible(true);
                        Object val = field.get(obj);
                        setCellValue(cell, val);
                    }
                } catch (Exception e) {
                    cell.setCellValue("");
                }
            }
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            if (sheet.getColumnWidth(i) < 3000) sheet.setColumnWidth(i, 3000);
        }

        // Set response headers
        String fileName = URLEncoder.encode(sheetName + ".xlsx", "UTF-8").replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        try (OutputStream os = response.getOutputStream()) {
            wb.write(os);
        }
        wb.close();
    }

    private static Field findField(Class<?> clazz, String name) {
        Class<?> c = clazz;
        while (c != null && c != Object.class) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static void setCellValue(Cell cell, Object val) {
        if (val == null) {
            cell.setCellValue("");
        } else if (val instanceof Number) {
            cell.setCellValue(((Number) val).doubleValue());
        } else if (val instanceof LocalDateTime) {
            cell.setCellValue(((LocalDateTime) val).format(DT_FMT));
        } else if (val instanceof LocalDate) {
            cell.setCellValue(((LocalDate) val).format(D_FMT));
        } else {
            cell.setCellValue(String.valueOf(val));
        }
    }
}
