package com.example.demo.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.demo.dto.request.TopicRequestDTO;
import com.example.demo.dto.response.TopicResponseDTO;
import com.example.demo.entity.TopicEntity;
import com.example.demo.repository.TopicRepository;
import com.example.demo.service.TopicService;
import com.example.demo.exception.NotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TopicServiceImpl implements TopicService {
    private final TopicRepository topicRepository;
    
    @Override
    public TopicResponseDTO createTopic(TopicRequestDTO request){
        TopicEntity topic = new TopicEntity();
        topic.setTopicName(request.getTopicName());
        topic.setImage(request.getImage());
        topic = topicRepository.save(topic);
        return TopicResponseDTO.builder()
                .topicId(topic.getTopicId())
                .topicName(topic.getTopicName())
                .image(topic.getImage())
                .build();
    }

    @Override
    public List<TopicResponseDTO> getAllTopics(){
        List<TopicEntity> topics = topicRepository.findAll();
        return topics.stream() //xử lý list: chuyển List<Entity> -> List<DTO>
                .map(topic -> TopicResponseDTO.builder() //mỗi TopicEntity -> TopicResponseDTO
                    .topicId(topic.getTopicId())
                    .topicName(topic.getTopicName())
                    .image(topic.getImage())
                    .build())
                .collect(Collectors.toList()); //biến stream thành List<TopicResponseDTO>
    }

    @Override
    public TopicResponseDTO getTopicById(Long id){
        TopicEntity topic = topicRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Không tìm thấy topic"));
        return TopicResponseDTO.builder()
                .topicId(topic.getTopicId())
                .topicName(topic.getTopicName())
                .image(topic.getImage())
                .build();
    }

    @Override
    public TopicResponseDTO updateTopic(Long id, TopicRequestDTO request){
        TopicEntity topic = topicRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Không tìm thấy topic"));
        topic.setTopicName(request.getTopicName());
        topic.setImage(request.getImage());
        topic = topicRepository.save(topic);
        return TopicResponseDTO.builder()
                .topicName(topic.getTopicName())
                .topicId(topic.getTopicId())
                .image((topic.getImage()))
                .build();
    }

    @Override
    public void deleteTopic(Long id) {
        topicRepository.deleteById(id);
    }
}
