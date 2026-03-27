package com.gym.service;

import com.gym.vo.PdfPageImageVO;
import com.gym.vo.PdfSplitResultVO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * PDF服务接口
 */
public interface PdfService {

    /**
     * 合并多个PDF文件
     *
     * @param files PDF文件列表
     * @param response HTTP响应
     */
    void mergePdfs(List<MultipartFile> files, HttpServletResponse response) throws IOException;

    /**
     * 拆分PDF文件（每页一个文件）
     *
     * @param file PDF文件
     * @return 拆分结果
     */
    PdfSplitResultVO splitPdf(MultipartFile file) throws IOException;

    /**
     * 按页码范围拆分PDF
     *
     * @param file PDF文件
     * @param startPage 起始页码（从1开始）
     * @param endPage 结束页码
     * @param response HTTP响应
     */
    void splitPdfByRange(MultipartFile file, Integer startPage, Integer endPage, HttpServletResponse response) throws IOException;

    /**
     * 将PDF转换为图片
     *
     * @param file PDF文件
     * @param dpi 图片DPI（默认150）
     * @return 图片信息列表
     */
    List<PdfPageImageVO> pdfToImages(MultipartFile file, Integer dpi) throws IOException;

    /**
     * 将图片列表转换为PDF
     *
     * @param files 图片文件列表
     * @param response HTTP响应
     */
    void imagesToPdf(List<MultipartFile> files, HttpServletResponse response) throws IOException;
}
