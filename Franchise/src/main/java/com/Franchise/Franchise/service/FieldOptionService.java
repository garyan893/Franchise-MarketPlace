package com.Franchise.Franchise.service;

import com.Franchise.Franchise.entity.FieldOption;
import com.Franchise.Franchise.repository.FieldOptionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class FieldOptionService {

    @Autowired
    private FieldOptionRepository fieldOptionRepository;

    private static final Map<String, List<String>> DEFAULT_OPTIONS = Map.of(
            "city", List.of("Mumbai", "Delhi", "Bengaluru", "Hyderabad", "Chennai", "Pune"),
            "state", List.of("Maharashtra", "Delhi", "Karnataka", "Telangana", "Tamil Nadu"),
            "category", List.of("Food & Beverage", "Retail", "Education", "Healthcare", "Technology")
    );

    public FieldOption addFieldOption(String fieldType, String value) {
        fieldType = fieldType.toLowerCase();
        log.info("Adding field option - type: {}, value: {}", fieldType, value);
        
        // Get the next display order
        List<FieldOption> existing = fieldOptionRepository.findByFieldType(fieldType);
        int nextOrder = existing.isEmpty() ? 1 : existing.size() + 1;
        
        FieldOption option = FieldOption.builder()
                .fieldType(fieldType)
                .value(value)
                .displayOrder(nextOrder)
                .build();
        
        return fieldOptionRepository.save(option);
    }

    public List<FieldOption> getFieldOptions(String fieldType) {
        fieldType = fieldType.toLowerCase();
        log.info("Fetching field options for type: {}", fieldType);
        List<FieldOption> options = fieldOptionRepository.findByFieldTypeOrderByDisplayOrder(fieldType);
        if (!options.isEmpty()) {
            return options;
        }

        List<String> defaults = DEFAULT_OPTIONS.getOrDefault(fieldType, List.of());
        for (int i = 0; i < defaults.size(); i++) {
            FieldOption option = FieldOption.builder()
                    .fieldType(fieldType)
                    .value(defaults.get(i))
                    .displayOrder(i + 1)
                    .build();
            fieldOptionRepository.save(option);
        }

        return fieldOptionRepository.findByFieldTypeOrderByDisplayOrder(fieldType);
    }

    public void deleteFieldOption(Long id) {
        log.info("Deleting field option with id: {}", id);
        fieldOptionRepository.deleteById(id);
    }

    public void validateFieldType(String fieldType) {
        List<String> validTypes = List.of("city", "state", "category");
        if (!validTypes.contains(fieldType.toLowerCase())) {
            throw new IllegalArgumentException("Invalid field type: " + fieldType);
        }
    }
}
