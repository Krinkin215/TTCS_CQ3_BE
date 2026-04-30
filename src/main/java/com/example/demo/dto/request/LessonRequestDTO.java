package com.example.demo.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class LessonRequestDTO {
    private Long topicId;
    @JsonAlias("name")
    private String lessonName;
    private Integer difficulty;
}
