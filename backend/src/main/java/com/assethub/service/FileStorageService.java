package com.assethub.service;

import com.assethub.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadDir;

    public FileStorageService(@Value("${app.storage.upload-dir}") String uploadDir) throws IOException {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "file.bin" : file.getOriginalFilename());
        String ext = "";
        int index = original.lastIndexOf('.');
        if (index >= 0) {
            ext = original.substring(index);
        }
        String fileName = UUID.randomUUID() + ext;
        try {
            Files.copy(file.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            return "/api/files/" + fileName;
        } catch (IOException ex) {
            throw new BusinessException(500, "文件保存失败");
        }
    }

    public Resource loadAsResource(String fileName) {
        try {
            Path file = uploadDir.resolve(fileName).normalize();
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new BusinessException(404, "文件不存在");
        } catch (IOException ex) {
            throw new BusinessException(404, "文件不存在");
        }
    }

    public String probeContentType(String fileName) {
        try {
            Path file = uploadDir.resolve(fileName).normalize();
            String contentType = Files.probeContentType(file);
            return contentType == null ? "application/octet-stream" : contentType;
        } catch (IOException ex) {
            return "application/octet-stream";
        }
    }

    public Path ensureFile(String fileName, String content) throws IOException {
        Path target = uploadDir.resolve(fileName);
        if (!Files.exists(target)) {
            Files.writeString(target, content);
        }
        return target;
    }
}
