package org.example.controller;

import org.example.dto.TspRequestDto;
import org.example.dto.TspResponseDto;
import org.example.service.TspService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tsp")
@CrossOrigin
public class TspController {

    private final TspService tspService;

    public TspController(TspService tspService) {
        this.tspService = tspService;
    }

    @PostMapping("/solve")
    public ResponseEntity<TspResponseDto> solve(@RequestBody TspRequestDto request) {
        TspResponseDto response = tspService.solve(request);
        return ResponseEntity.ok(response);
    }
}


