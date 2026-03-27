package com.gym.vo;

import lombok.Data;

/**
 * PDF页面图片信息
 */
@Data
public class PdfPageImageVO {
    /**
     * 页码
     */
    private Integer pageNumber;

    /**
     * 图片URL
     */
    private String imageUrl;

    /**
     * 图片宽度
     */
    private Integer width;

    /**
     * 图片高度
     */
    private Integer height;

    public PdfPageImageVO() {
    }

    public PdfPageImageVO(Integer pageNumber, String imageUrl, Integer width, Integer height) {
        this.pageNumber = pageNumber;
        this.imageUrl = imageUrl;
        this.width = width;
        this.height = height;
    }
}
