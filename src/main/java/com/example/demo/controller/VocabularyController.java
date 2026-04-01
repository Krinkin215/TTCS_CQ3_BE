package com.example.demo.controller;

import java.util.List;

import com.example.demo.service.CsvImportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.request.VocabularyRequestDTO;
import com.example.demo.dto.response.VocabularyResponseDTO;
import com.example.demo.service.VocabularyService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/vocabularies")
@RequiredArgsConstructor
public class VocabularyController {
    private final VocabularyService vocabularyService;
    private final CsvImportService csvImportService;

    @PostMapping
    public VocabularyResponseDTO createVocab(@RequestBody VocabularyRequestDTO request){
        return vocabularyService.createVocab(request);
    }

    @GetMapping
    public List<VocabularyResponseDTO> getAllVocabs(){

        return vocabularyService.getAllVocabs();
    }

    @GetMapping("/{id}")
    public VocabularyResponseDTO getVocabById(@PathVariable Long id){

        return vocabularyService.getVocabById(id);
    }

    @PutMapping("/{id}")
    public VocabularyResponseDTO updateVocab(@PathVariable Long id, @RequestBody VocabularyRequestDTO request){
        return vocabularyService.updateVocab(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteVocab(@PathVariable Long id){

        vocabularyService.deleteVocab(id);
    }

    @PostMapping("/import/topic/{topicId}")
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
