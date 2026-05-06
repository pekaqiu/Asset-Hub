package com.assethub.dto;

import com.assethub.domain.enums.NoticeStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class NoticeDtos {

    public record NoticeRequest(
            @NotBlank(message = "公告标题不能为空")
            String title,
            @NotBlank(message = "公告内容不能为空")
            String content,
            NoticeStatus status
    ) {}

    public record NoticeResponse(
            Long id,
            String title,
            String content,
            NoticeStatus status,
            LocalDateTime createdAt
    ) {}
}

