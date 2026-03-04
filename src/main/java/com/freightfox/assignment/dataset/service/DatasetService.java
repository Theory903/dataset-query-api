package com.freightfox.assignment.dataset.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.freightfox.assignment.dataset.dto.InsertResponseDto;
import com.freightfox.assignment.dataset.model.DatasetRecord;
import com.freightfox.assignment.dataset.repository.DatasetRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DatasetService {

    private final DatasetRecordRepository repository;
    private final ObjectMapper objectMapper;

    public InsertResponseDto insertRecord(String datasetName, Map<String, Object> data) {
        try {
            String jsonData = objectMapper.writeValueAsString(data);
            DatasetRecord record = DatasetRecord.builder()
                    .datasetName(datasetName)
                    .jsonData(jsonData)
                    .build();

            DatasetRecord saved = repository.save(record);

            return new InsertResponseDto(
                    "Record added successfully",
                    datasetName,
                    saved.getId());
        } catch (JsonProcessingException e) {
            log.error("Error serializing json data", e);
            throw new IllegalArgumentException("Invalid request data");
        }
    }

    public Map<String, Object> queryDataset(String datasetName, String groupBy, String sortBy, String order) {
        List<DatasetRecord> records = repository.findByDatasetName(datasetName);
        if (records.isEmpty()) {
            throw new IllegalArgumentException("Dataset does not exist");
        }

        List<Map<String, Object>> parsedRecords = new ArrayList<>();
        TypeReference<Map<String, Object>> typeRef = new TypeReference<>() {
        };
        for (DatasetRecord current : records) {
            try {
                parsedRecords.add(objectMapper.readValue(current.getJsonData(), typeRef));
            } catch (JsonProcessingException e) {
                log.warn("Could not parse json data for record {}", current.getId(), e);
            }
        }

        if (StringUtils.hasText(groupBy)) {
            // Check if field exists in any record
            boolean fieldExists = parsedRecords.stream()
                    .anyMatch(rec -> rec.containsKey(groupBy));
            if (!fieldExists) {
                throw new IllegalArgumentException("Invalid groupBy field");
            }

            Map<String, List<Map<String, Object>>> grouped = parsedRecords.stream()
                    .collect(Collectors.groupingBy(
                            rec -> String.valueOf(rec.getOrDefault(groupBy, "null")),
                            LinkedHashMap::new, // To maintain ordered map optionally
                            Collectors.toList()));
            return Map.of("groupedRecords", grouped);
        }

        if (StringUtils.hasText(sortBy)) {
            boolean fieldExists = parsedRecords.stream()
                    .anyMatch(rec -> rec.containsKey(sortBy));
            if (!fieldExists) {
                throw new IllegalArgumentException("Invalid sortBy field");
            }

            Comparator<Map<String, Object>> comparator = (m1, m2) -> {
                Object val1 = m1.get(sortBy);
                Object val2 = m2.get(sortBy);

                if (val1 == null && val2 == null)
                    return 0;
                if (val1 == null)
                    return -1;
                if (val2 == null)
                    return 1;

                if (val1 instanceof Comparable && val1.getClass().equals(val2.getClass())) {
                    @SuppressWarnings("unchecked")
                    Comparable<Object> comp1 = (Comparable<Object>) val1;
                    return comp1.compareTo(val2);
                }
                return val1.toString().compareTo(val2.toString());
            };

            if ("desc".equalsIgnoreCase(order)) {
                comparator = comparator.reversed();
            }

            parsedRecords.sort(comparator);
            return Map.of("sortedRecords", parsedRecords);
        }

        // Error if no valid params
        throw new IllegalArgumentException("Invalid request data: Must provide groupBy or sortBy");
    }
}
