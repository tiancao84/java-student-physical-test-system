package com.student.physicaltest.pdf;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.student.physicaltest.commons.Student;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class PDFReportGenerator {
    // 生成PDF报告（参数：学生列表、BMI分布、达标率、保存路径）
    public void generateReport(List<Student> students, Map<String, Integer> bmiDistribution, 
    		double qualifiedRate, String filePath) throws DocumentException, IOException {
        // 1. 配置中文字体）
        BaseFont chineseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        // 字体样式定义
        Font titleFont = new Font(chineseFont, 18, Font.BOLD, BaseColor.BLUE); // 标题字体
        Font infoFont = new Font(chineseFont, 12, Font.NORMAL); // 普通文本字体
        Font tableHeaderFont = new Font(chineseFont, 11, Font.BOLD); // 表格表头字体
        Font tableContentFont = new Font(chineseFont, 10, Font.NORMAL); // 表格内容字体
        // 2. 创建PDF文档（A4纸，边距50）
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open(); // 打开文档
        // 3. 添加标题
        Paragraph title = new Paragraph("学生体测数据报告", titleFont);
        title.setAlignment(Element.ALIGN_CENTER); // 居中
        document.add(title);
        document.add(Chunk.NEWLINE); // 换行
        // 4. 添加统计信息
        Paragraph stats = new Paragraph();
        stats.add(new Chunk(" 统计概览：\n", infoFont));
        stats.add(new Chunk("总测试人数：" + students.size() + " 人\n", infoFont));
        stats.add(new Chunk("整体达标率：" + qualifiedRate + "%\n", infoFont));
        stats.add(new Chunk("BMI分布详情：\n", infoFont));
        // 遍历BMI分布，显示每个分类的人数和占比
        for (Map.Entry<String, Integer> entry : bmiDistribution.entrySet()) {
            String category = entry.getKey();
            int count = entry.getValue();
            double percentage = Math.round(count * 100.0 / students.size()) / 100.0;
            stats.add(new Chunk("  - " + category + "：" + count + " 人（" + percentage + "%）\n", infoFont));
        }
        document.add(stats);
        document.add(Chunk.NEWLINE); // 换行
        // 5. 添加学生详情表格
        PdfPTable table = new PdfPTable(6); // 6列表格
        table.setWidthPercentage(100); // 表格宽度占满页面
        table.setSpacingBefore(10); // 表格上方间距
        // 表格表头
        String[] headers = {"学号", "姓名", "身高(m)", "体重(kg)", "BMI值", "达标状态"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, tableHeaderFont));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY); // 表头背景色
            cell.setHorizontalAlignment(Element.ALIGN_CENTER); // 文字居中
            table.addCell(cell);
        }
        // 表格内容
        for (Student student : students) {
            table.addCell(new PdfPCell(new Phrase(student.getStudentId(), tableContentFont)));
            table.addCell(new PdfPCell(new Phrase(student.getName(), tableContentFont)));
            table.addCell(new PdfPCell(new Phrase(String.format("%.2f", student.getHeight()), tableContentFont)));
            table.addCell(new PdfPCell(new Phrase(String.format("%.2f", student.getWeight()), tableContentFont)));
            table.addCell(new PdfPCell(new Phrase(String.format("%.2f", student.getBmi()), tableContentFont)));
            // 达标状态标红/绿
            Font statusFont = new Font(chineseFont, 10, Font.BOLD);
            statusFont.setColor(student.isQualified() ? BaseColor.GREEN : BaseColor.RED);
            table.addCell(new PdfPCell(new Phrase(student.isQualified() ? "达标" : "未达标", statusFont)));
        }
        document.add(table); // 添加表格到文档
        // 6. 关闭文档
        document.close();
        System.out.println(" PDF报告生成成功！文件路径：" + new File(filePath).getAbsolutePath());
    }
}