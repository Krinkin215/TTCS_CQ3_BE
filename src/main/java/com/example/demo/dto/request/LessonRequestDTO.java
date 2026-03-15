package com.example.demo.dto.request;

import lombok.Data;

@Data
public class LessonRequestDTO {
    private Long topicId;
    private String lessonName;
    private Integer difficulty;
}
