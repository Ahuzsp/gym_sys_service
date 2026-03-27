package com.gym.controller;

import com.gym.common.CommonResult;
import com.gym.service.PdfService;
import com.gym.vo.PdfPageImageVO;
import com.gym.vo.PdfSplitResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;

/**
 * PDF处理控制器
 */
@RestController
@RequestMapping("/api/pdf")
public class PdfController {

    @Autowired
    private PdfService pdfService;

    /**
     * 合并多个PDF文件
     *
     * @param files PDF文件列表
     */
    @PostMapping("/merge")
    public void mergePdfs(@RequestParam("files") List<MultipartFile> files, HttpServletResponse response) {
        try {
            if (files == null || files.isEmpty()) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":400,\"message\":\"请上传至少一个PDF文件\"}");
                return;
            }

            pdfService.mergePdfs(files, response);
        } catch (IOException e) {
            e.printStackTrace();
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":500,\"message\":\"合并失败：" + e.getMessage() + "\"}");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * 拆分PDF文件（每页一个文件）
     *
     * @param file PDF文件
     * @return 拆分结果
     */
    @PostMapping("/split")
    public CommonResult<PdfSplitResultVO> splitPdf(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return CommonResult.failed("请上传PDF文件");
            }

            PdfSplitResultVO result = pdfService.splitPdf(file);
            return CommonResult.success(result, "拆分成功");
        } catch (IOException e) {
            e.printStackTrace();
            return CommonResult.failed("拆分失败：" + e.getMessage());
        }
    }

    /**
     * 按页码范围拆分PDF
     *
     * @param file PDF文件
     * @param startPage 起始页码（从1开始）
     * @param endPage 结束页码
     */
    @PostMapping("/split/range")
    public void splitPdfByRange(
            @RequestParam("file") MultipartFile file,
            @RequestParam("startPage") Integer startPage,
            @RequestParam("endPage") Integer endPage,
            HttpServletResponse response) {
        try {
            if (file.isEmpty()) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":400,\"message\":\"请上传PDF文件\"}");
                return;
            }

            if (startPage == null || endPage == null || startPage < 1 || endPage < startPage) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":400,\"message\":\"页码范围无效\"}");
                return;
            }

            pdfService.splitPdfByRange(file, startPage, endPage, response);
        } catch (IllegalArgumentException e) {
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":400,\"message\":\"" + e.getMessage() + "\"}");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        } catch (IOException e) {
            e.printStackTrace();
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":500,\"message\":\"拆分失败：" + e.getMessage() + "\"}");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * 将PDF转换为图片
     *
     * @param file PDF文件
     * @param dpi 图片DPI（可选，默认150）
     * @return 图片信息列表
     */
    @PostMapping("/to-images")
    public CommonResult<List<PdfPageImageVO>> pdfToImages(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "dpi", required = false, defaultValue = "150") Integer dpi) {
        try {
            if (file.isEmpty()) {
                return CommonResult.failed("请上传PDF文件");
            }

            List<PdfPageImageVO> images = pdfService.pdfToImages(file, dpi);
            return CommonResult.success(images, "转换成功");
        } catch (IOException e) {
            e.printStackTrace();
            return CommonResult.failed("转换失败：" + e.getMessage());
        }
    }

    /**
     * 将图片列表转换为PDF
     *
     * @param files 图片文件列表（按顺序）
     */
    @PostMapping("/images-to-pdf")
    public void imagesToPdf(@RequestParam("files") List<MultipartFile> files, HttpServletResponse response) {
        try {
            if (files == null || files.isEmpty()) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":400,\"message\":\"请上传至少一个图片文件\"}");
                return;
            }

            pdfService.imagesToPdf(files, response);
        } catch (IOException e) {
            e.printStackTrace();
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":500,\"message\":\"转换失败：" + e.getMessage() + "\"}");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
}
