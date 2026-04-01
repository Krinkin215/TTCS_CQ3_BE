package com.example.demo.controller;

import java.util.List;

import com.example.demo.service.CsvImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.request.TopicRequestDTO;
import com.example.demo.dto.response.TopicResponseDTO;
import com.example.demo.service.TopicService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;
    private final CsvImportService csvImportService;

    @PostMapping
    public TopicResponseDTO createTopic(@RequestBody TopicRequestDTO request){
        return topicService.createTopic(request);
    }

    @GetMapping
    public List<TopicResponseDTO> getAllTopics(){

        return topicService.getAllTopics();
    }

    @GetMapping("/{id}")
    public TopicResponseDTO getTopicById(@PathVariable Long id){
        return topicService.getTopicById(id);
    }

    @PutMapping("/{id}")
    public TopicResponseDTO updateTopic(@PathVariable Long id, @RequestBody TopicRequestDTO request){
        return topicService.updateTopic(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteTopic(@PathVariable Long id){
        topicService.deleteTopic(id);
    }

    @PostMapping("/{topicId}/vocabularies/import")
    public ResponseEntity<String> importCSV(@PathVariable Long topicId, @RequestParam("file") MultipartFile file) {

        if(file.isEmpty() || !file.getOriginalFilename().endsWith(".csv")) {
            return ResponseEntity.badRequest().body("Không đúng định dạng file csv");
        }
        try {
            String result = csvImportService.importFromCSV(topicId, file);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(e.getMessage());
        }
    }
}
