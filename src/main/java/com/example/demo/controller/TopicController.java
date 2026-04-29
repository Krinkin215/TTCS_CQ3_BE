package com.example.demo.controller;

import java.util.List;

import com.example.demo.dto.response.VocabularyResponseDTO;
import com.example.demo.service.CsvImportService;
import com.example.demo.service.VocabularyService;
import org.springframework.http.HttpStatus;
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
    private final VocabularyService vocabularyService;

    @PostMapping
    public ResponseEntity<TopicResponseDTO> createTopic(@RequestBody TopicRequestDTO request){
        return ResponseEntity.status(HttpStatus.CREATED).body(topicService.createTopic(request));
    }

    @GetMapping
    public ResponseEntity<List<TopicResponseDTO>> getAllTopics(){

        return ResponseEntity.ok(topicService.getAllTopics());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TopicResponseDTO> getTopicById(@PathVariable Long id){

        return ResponseEntity.ok(topicService.getTopicById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TopicResponseDTO> updateTopic(@PathVariable Long id, @RequestBody TopicRequestDTO request){

        return ResponseEntity.ok(topicService.updateTopic(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTopic(@PathVariable Long id){

        topicService.deleteTopic(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{topicId}/vocabularies/import")
    public ResponseEntity<?> importCSV(@PathVariable Long topicId, @RequestParam("file") MultipartFile file) {

        if(file.isEmpty() || !file.getOriginalFilename().endsWith(".csv")) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", "Không đúng định dạng file csv"));
        }
        try {
            // Tạm thời hardcode adminId = 1L giống AdminVocabularyController
            Long adminId = 1L; 
            java.util.Map<String, Object> result = csvImportService.importForAdmin(file, topicId, null, adminId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/vocabularies")
    public ResponseEntity<List<VocabularyResponseDTO>> getVocabsByTopicId(@PathVariable("id") Long topicId) {
        return ResponseEntity.ok(vocabularyService.getVocabsByTopicId(topicId));
    }
}
