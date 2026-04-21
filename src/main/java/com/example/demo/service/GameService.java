package com.example.demo.service;

import com.example.demo.dto.request.GameFinishRequestDTO;
import com.example.demo.dto.request.GameInitRequestDTO;
import org.aspectj.weaver.patterns.TypePatternQuestions;

import java.util.List;

public interface GameService {

    List<TypePatternQuestions.Question> generateQuestions(String email, String gameType, GameInitRequestDTO request);
    void processGameResult(String email, String gameType, GameFinishRequestDTO request);
}
