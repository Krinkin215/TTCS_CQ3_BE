package com.example.demo.controller;

// import com.example.demo.dto.request.CreateCollectionRequest;
import com.example.demo.dto.response.CollectionVocabResponse;
import com.example.demo.entity.CollectionEntity;
// import com.example.demo.security.UserPrincipal;
import com.example.demo.service.CollectionService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collections")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    // // 🔹 1. Lấy danh sách collection
    // @GetMapping
    // public ResponseEntity<List<CollectionEntity>> getCollections(
    //         @AuthenticationPrincipal UserPrincipal user) {

    //     List<CollectionEntity> collections =
    //             collectionService.getUserCollections(user.getId());

    //     return ResponseEntity.ok(collections);
    // }

    // // 🔹 2. Tạo collection
    // @PostMapping
    // public ResponseEntity<CollectionEntity> createCollection(
    //         @AuthenticationPrincipal UserPrincipal user,
    //         @RequestBody CreateCollectionRequest request) {

    //     CollectionEntity collection = collectionService.createCollection(
    //             user.getId(),
    //             request.getName(),
    //             request.getDescription()
    //     );

    //     return ResponseEntity.status(HttpStatus.CREATED).body(collection);
    // }

    // // 🔹 3. Xóa collection
    // @DeleteMapping("/{id}")
    // public ResponseEntity<Void> deleteCollection(@PathVariable Long id) {
    //     collectionService.deleteCollection(id);
    //     return ResponseEntity.noContent().build(); // 204
    // }

    // 🔹 4. Lấy vocab trong collection
    @GetMapping("/{id}/vocabs")
    public ResponseEntity<List<CollectionVocabResponse>> getVocabs(@PathVariable Long id) {

        List<CollectionVocabResponse> vocabs =
                collectionService.getVocabsInCollection(id);

        return ResponseEntity.ok(vocabs);
    }

    // // 🔹 5. Thêm vocab vào collection
    // @PostMapping("/{id}/vocabs/{vocabId}")
    // public ResponseEntity<Void> addVocab(
    //         @PathVariable Long id,
    //         @PathVariable Long vocabId) {

    //     collectionService.addVocabToCollection(id, vocabId);
    //     return ResponseEntity.status(HttpStatus.CREATED).build();
    // }
}