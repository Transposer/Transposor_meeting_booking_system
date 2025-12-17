package com.meeting.util;

import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class FileUploadUtil {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadUtil.class);

    /**
     * 上传图片文件
     * 
     * @param file       上传的文件
     * @param uploadPath 上传路径
     * @return 文件访问路径
     * @throws IOException
     */
    public static String uploadImage(MultipartFile file, String uploadPath) throws IOException {
        logger.info("开始上传图片，上传路径: {}", uploadPath);

        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 检查文件大小（5MB限制）
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("文件大小不能超过5MB");
        }

        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        if (!isImageFile(fileExtension)) {
            throw new IllegalArgumentException("只支持jpg、jpeg、png、gif格式的图片");
        }

        // 创建上传目录
        File uploadDir = new File(uploadPath);
        logger.info("检查上传目录是否存在: {}", uploadDir.getAbsolutePath());

        if (!uploadDir.exists()) {
            logger.info("创建上传目录: {}", uploadDir.getAbsolutePath());
            boolean created = uploadDir.mkdirs();
            if (!created) {
                throw new IOException("无法创建上传目录: " + uploadDir.getAbsolutePath());
            }
        }

        // 检查目录写入权限
        if (!uploadDir.canWrite()) {
            throw new IOException("上传目录没有写入权限: " + uploadDir.getAbsolutePath());
        }

        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString() + fileExtension;
        Path filePath = Paths.get(uploadPath, fileName);

        logger.info("准备保存文件到: {}", filePath.toAbsolutePath());

        // 保存文件
        Files.copy(file.getInputStream(), filePath);

        logger.info("图片上传成功: {}", fileName);
        return fileName;
    }

    /**
     * 获取文件扩展名
     */
    private static String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".")).toLowerCase();
    }

    /**
     * 检查是否为图片文件
     */
    private static boolean isImageFile(String extension) {
        return extension.equals(".jpg") || extension.equals(".jpeg") ||
                extension.equals(".png") || extension.equals(".gif");
    }

    /**
     * 删除文件
     */
    public static boolean deleteFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }
}