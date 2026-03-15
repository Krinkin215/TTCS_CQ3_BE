package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.request.VocabularyRequestDTO;
import com.example.demo.dto.response.VocabularyResponseDTO;
import com.example.demo.service.VocabularyService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/vocabularies")
@RequiredArgsConstructor
public class VocabularyController {
    private final VocabularyService vocabularyService;
    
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
}
