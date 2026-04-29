package com.Franchise.Franchise.repository;

import com.Franchise.Franchise.entity.FieldOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FieldOptionRepository extends JpaRepository<FieldOption, Long> {
    List<FieldOption> findByFieldTypeOrderByDisplayOrder(String fieldType);
    List<FieldOption> findByFieldType(String fieldType);
    void deleteByIdAndFieldType(Long id, String fieldType);
}
