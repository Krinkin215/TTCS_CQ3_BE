package com.example.demo.repository;

import com.example.demo.entity.UserVocabProgressEntity;
import com.example.demo.enums.VocabStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserVocabProgressRepository extends JpaRepository<UserVocabProgressEntity, Long> {

    //Tìm tiến trình cũ của 1 user cụ thể trên 1 từ vựng cụ thể
    Optional<UserVocabProgressEntity> findByUser_EmailAndVocab_VocabId(String email, Long vocabId);

    //Lấy từ theo trạng thái cụ thể user, ưu tiên thẻ chưa học xếp lên trên
    List<UserVocabProgressEntity> findByUser_EmailAndStatusInOrderByLastLearnAsc(String email, List<VocabStatus> status);

}
