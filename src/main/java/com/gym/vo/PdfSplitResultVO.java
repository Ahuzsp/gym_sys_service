package com.gym.vo;

import lombok.Data;

import java.util.List;

/**
 * PDF拆分结果
 */
@Data
public class PdfSplitResultVO {
    /**
     * 总页数
     */
    private Integer totalPages;

    /**
     * 拆分后的PDF文件路径列表
     */
    private List<String> pdfUrls;

    public PdfSplitResultVO() {
    }

    public PdfSplitResultVO(Integer totalPages, List<String> pdfUrls) {
        this.totalPages = totalPages;
        this.pdfUrls = pdfUrls;
    }
}
