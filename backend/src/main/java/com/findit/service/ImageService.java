package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.findit.common.BusinessException;
import com.findit.entity.ItemImage;
import com.findit.mapper.ItemImageMapper;
import com.findit.security.SecurityUtils;
import com.findit.vo.ImageVO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageService {

    private static final long MAX_SIZE = 5 * 1024 * 1024;
    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp",
            "image/gif", "gif"
    );

    private final ItemImageMapper imageMapper;

    @Value("${findit.upload-dir:./uploads}")
    private String uploadDir;

    private Path uploadRoot;

    @PostConstruct
    public void init() {
        uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadRoot);
        } catch (IOException ex) {
            throw new IllegalStateException("无法创建图片上传目录: " + uploadRoot, ex);
        }
    }

    @Transactional
    public ImageVO upload(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.badRequest("请选择要上传的图片");
        }
        if (file.getSize() > MAX_SIZE) {
            throw BusinessException.badRequest("图片大小不能超过 5MB");
        }
        String contentType = file.getContentType();
        String extension = contentType == null ? null : ALLOWED_TYPES.get(contentType.toLowerCase());
        if (extension == null) {
            throw BusinessException.badRequest("仅支持 JPG、PNG、WEBP、GIF 格式的图片");
        }
        String folder = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path folderPath = uploadRoot.resolve(folder).normalize();
        if (!folderPath.startsWith(uploadRoot)) {
            throw BusinessException.badRequest("非法的存储路径");
        }
        Path target = folderPath.resolve(filename).normalize();
        if (!target.startsWith(uploadRoot)) {
            throw BusinessException.badRequest("非法的文件路径");
        }
        try {
            Files.createDirectories(folderPath);
            file.transferTo(target.toFile());
        } catch (IOException ex) {
            log.error("Failed to store upload file", ex);
            throw BusinessException.badRequest("图片保存失败，请稍后重试");
        }

        String url = "/uploads/" + folder + "/" + filename;
        ItemImage image = new ItemImage();
        image.setUploaderId(userId);
        image.setUrl(url);
        image.setOriginalName(safeOriginalName(file.getOriginalFilename()));
        image.setSize(file.getSize());
        image.setContentType(contentType);
        image.setSortOrder(0);
        try {
            imageMapper.insert(image);
        } catch (RuntimeException ex) {
            deletePhysicalFile(url);
            throw ex;
        }
        return ImageVO.from(image);
    }

    @Transactional
    public void deleteUpload(Long userId, Long imageId) {
        ItemImage image = imageMapper.selectById(imageId);
        if (image == null) {
            throw BusinessException.notFound("图片不存在");
        }
        boolean admin = SecurityUtils.isAdmin();
        if (!admin && !userId.equals(image.getUploaderId())) {
            throw BusinessException.forbidden("不能删除他人上传的图片");
        }
        removeImage(image);
    }

    /**
     * 将上传图片绑定到物品。imageIds 为 null 时表示不调整现有图片；空列表表示移除全部图片。
     */
    @Transactional
    public void attachImages(String itemType, Long itemId, Long userId, List<Long> imageIds) {
        if (imageIds == null) {
            return;
        }
        Set<Long> desiredIds = new LinkedHashSet<>(imageIds);
        if (desiredIds.size() > 4) {
            throw BusinessException.badRequest("最多上传 4 张图片");
        }
        List<ItemImage> current = imageMapper.selectList(Wrappers.<ItemImage>lambdaQuery()
                .eq(ItemImage::getItemType, itemType)
                .eq(ItemImage::getItemId, itemId));
        for (ItemImage existing : current) {
            if (!desiredIds.contains(existing.getId())) {
                removeImage(existing);
            }
        }
        int order = 0;
        for (Long imageId : desiredIds) {
            ItemImage image = imageMapper.selectById(imageId);
            if (image == null) {
                throw BusinessException.badRequest("图片不存在或已删除");
            }
            if (!userId.equals(image.getUploaderId())) {
                throw BusinessException.forbidden("不能使用他人上传的图片");
            }
            if (image.getItemId() != null
                    && (!itemType.equals(image.getItemType()) || !itemId.equals(image.getItemId()))) {
                throw BusinessException.conflict("图片已绑定到其他物品");
            }
            image.setItemType(itemType);
            image.setItemId(itemId);
            image.setSortOrder(order++);
            imageMapper.updateById(image);
        }
    }

    @Transactional
    public void removeImagesForItem(String itemType, Long itemId) {
        List<ItemImage> images = imageMapper.selectList(Wrappers.<ItemImage>lambdaQuery()
                .eq(ItemImage::getItemType, itemType)
                .eq(ItemImage::getItemId, itemId));
        images.forEach(this::removeImage);
    }

    @Transactional
    public List<ImageVO> listUnbound(Long userId) {
        List<ItemImage> images = imageMapper.selectList(Wrappers.<ItemImage>lambdaQuery()
                .eq(ItemImage::getUploaderId, userId)
                .isNull(ItemImage::getItemId)
                .orderByDesc(ItemImage::getCreatedAt));
        return images.stream().map(ImageVO::from).toList();
    }

    private void removeImage(ItemImage image) {
        imageMapper.deleteById(image.getId());
        deletePhysicalFile(image.getUrl());
    }

    private void deletePhysicalFile(String url) {
        if (!StringUtils.hasText(url) || !url.startsWith("/uploads/")) {
            return;
        }
        String relative = url.substring("/uploads/".length());
        try {
            Path file = uploadRoot.resolve(relative).normalize();
            if (file.startsWith(uploadRoot)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException ex) {
            log.warn("Failed to delete physical image {}", url, ex);
        }
    }

    private String safeOriginalName(String original) {
        if (!StringUtils.hasText(original)) {
            return "image";
        }
        String cleaned = original.replaceAll("[\\\\/]", "_").trim();
        if (cleaned.length() > 180) {
            cleaned = cleaned.substring(cleaned.length() - 180);
        }
        return cleaned;
    }
}
