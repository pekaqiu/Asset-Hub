package com.assethub.controller;

import com.assethub.common.ApiResponse;
import com.assethub.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/files")
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<String> upload(@RequestPart("file") MultipartFile file) {
        return ApiResponse.ok(fileStorageService.store(file));
    }

    @GetMapping("/{fileName:.+}")
    public ResponseEntity<Resource> file(@PathVariable String fileName) {
        Resource resource = fileStorageService.loadAsResource(fileName);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fileStorageService.probeContentType(fileName)))
                .body(resource);
    }
}
