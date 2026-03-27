package com.gym.service.impl;

import com.gym.service.PdfService;
import com.gym.vo.PdfPageImageVO;
import com.gym.vo.PdfSplitResultVO;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

/**
 * PDF服务实现类
 */
@Service
public class PdfServiceImpl implements PdfService {

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    /**
     * 合并多个PDF文件
     */
    @Override
    public void mergePdfs(List<MultipartFile> files, HttpServletResponse response) throws IOException {
        PDFMergerUtility merger = new PDFMergerUtility();

        // 添加所有PDF文件到合并器
        for (MultipartFile file : files) {
            merger.addSource(file.getInputStream());
        }

        // 设置输出流
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        merger.setDestinationStream(out);
        merger.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly());

        // 输出到响应流
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=merged.pdf");
        response.getOutputStream().write(out.toByteArray());
    }

    /**
     * 拆分PDF文件（每页一个文件）
     */
    @Override
    public PdfSplitResultVO splitPdf(MultipartFile file) throws IOException {
        List<String> pdfUrls = new ArrayList<>();

        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            int totalPages = doc.getNumberOfPages();

            for (int i = 0; i < totalPages; i++) {
                try (PDDocument singlePageDoc = new PDDocument()) {
                    singlePageDoc.addPage(doc.getPage(i));

                    // 保存到字节数组
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    singlePageDoc.save(out);

                    // 转换为base64
                    String base64Pdf = "data:application/pdf;base64," + Base64.getEncoder().encodeToString(out.toByteArray());

                    pdfUrls.add(base64Pdf);
                }
            }

            return new PdfSplitResultVO(totalPages, pdfUrls);
        }
    }

    /**
     * 按页码范围拆分PDF
     */
    @Override
    public void splitPdfByRange(MultipartFile file, Integer startPage, Integer endPage, HttpServletResponse response) throws IOException {
        try (PDDocument doc = PDDocument.load(file.getInputStream());
             PDDocument newDoc = new PDDocument()) {

            int totalPages = doc.getNumberOfPages();

            // 验证页码范围
            if (startPage < 1 || endPage > totalPages || startPage > endPage) {
                throw new IllegalArgumentException("页码范围无效");
            }

            // 提取指定范围的页面（PDF页码从0开始，用户输入从1开始）
            for (int i = startPage - 1; i < endPage; i++) {
                newDoc.addPage(doc.getPage(i));
            }

            // 输出到响应流
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            newDoc.save(out);

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=split_pages_" + startPage + "-" + endPage + ".pdf");
            response.getOutputStream().write(out.toByteArray());
        }
    }

    /**
     * 将PDF转换为图片
     */
    @Override
    public List<PdfPageImageVO> pdfToImages(MultipartFile file, Integer dpi) throws IOException {
        // 默认DPI为150
        if (dpi == null || dpi <= 0) {
            dpi = 150;
        }

        List<PdfPageImageVO> images = new ArrayList<>();

        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            PDFRenderer renderer = new PDFRenderer(doc);

            int totalPages = doc.getNumberOfPages();
            for (int i = 0; i < totalPages; i++) {
                // 渲染页面为图片
                BufferedImage image = renderer.renderImageWithDPI(i, dpi);

                // 将图片写入字节数组
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ImageIO.write(image, "PNG", out);

                // 转换为base64
                String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());

                // 添加到结果列表
                images.add(new PdfPageImageVO(
                        i + 1,
                        base64Image,
                        image.getWidth(),
                        image.getHeight()
                ));
            }
        }

        return images;
    }

    /**
     * 将图片列表转换为PDF
     */
    @Override
    public void imagesToPdf(List<MultipartFile> files, HttpServletResponse response) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            for (MultipartFile file : files) {
                // 读取图片
                BufferedImage image = ImageIO.read(file.getInputStream());
                if (image == null) {
                    throw new IOException("无法读取图片文件: " + file.getOriginalFilename());
                }

                // 创建与图片尺寸相同的页面
                PDPage page = new PDPage(new PDRectangle(image.getWidth(), image.getHeight()));
                doc.addPage(page);

                // 将图片写入PDF
                byte[] imageBytes = file.getBytes();
                String formatName = getImageFormat(file.getOriginalFilename());
                PDImageXObject pdImage = PDImageXObject.createFromByteArray(
                        doc,
                        imageBytes,
                        formatName
                );

                try (PDPageContentStream contentStream = new PDPageContentStream(doc, page)) {
                    contentStream.drawImage(pdImage, 0, 0);
                }
            }

            // 输出到响应流
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=generated.pdf");
            response.getOutputStream().write(out.toByteArray());
        }
    }

    /**
     * 根据文件名获取图片格式
     */
    private String getImageFormat(String fileName) {
        if (fileName == null) {
            return "png";
        }
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
            return "jpg";
        } else if (lowerName.endsWith(".gif")) {
            return "gif";
        } else if (lowerName.endsWith(".bmp")) {
            return "bmp";
        }
        return "png";
    }
}
