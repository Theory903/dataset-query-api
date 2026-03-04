package com.freightfox.assignment.dataset.controller;

import com.freightfox.assignment.dataset.dto.InsertResponseDto;
import com.freightfox.assignment.dataset.service.DatasetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dataset")
@RequiredArgsConstructor
public class DatasetController {

    private final DatasetService datasetService;

    @PostMapping("/{datasetName}/record")
    public ResponseEntity<InsertResponseDto> insertRecord(
            @PathVariable String datasetName,
            @RequestBody Map<String, Object> data) {

        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Invalid request data");
        }

        InsertResponseDto response = datasetService.insertRecord(datasetName, data);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{datasetName}/query")
    public ResponseEntity<Object> queryDataset(
            @PathVariable String datasetName,
            @RequestParam(required = false) String groupBy,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String order) {

        if ((groupBy == null || groupBy.isBlank()) && (sortBy == null || sortBy.isBlank())) {
            throw new IllegalArgumentException("Invalid request: Must provide groupBy or sortBy");
        }

        if (groupBy != null && !groupBy.isBlank() && sortBy != null && !sortBy.isBlank()) {
            throw new IllegalArgumentException("Invalid request: Provide either groupBy or sortBy, not both");
        }

        Map<String, Object> response = datasetService.queryDataset(datasetName, groupBy, sortBy, order);
        return ResponseEntity.ok(response);
    }
}
