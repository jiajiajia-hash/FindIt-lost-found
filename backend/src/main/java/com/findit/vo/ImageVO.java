package com.findit.vo;

import com.findit.entity.ItemImage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageVO {
    private Long id;
    private String url;

    public static ImageVO from(ItemImage image) {
        return new ImageVO(image.getId(), image.getUrl());
    }
}
