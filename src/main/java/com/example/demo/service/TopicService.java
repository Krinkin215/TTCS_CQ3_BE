package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.request.TopicRequestDTO;
import com.example.demo.dto.response.TopicResponseDTO;

public interface TopicService {
    TopicResponseDTO createTopic(TopicRequestDTO request);
    List<TopicResponseDTO> getAllTopics();
    TopicResponseDTO getTopicById(Long id);
    TopicResponseDTO updateTopic(Long id, TopicRequestDTO request);
    void deleteTopic(Long id);
}
