package com.simple_cabinet_medical.Backend.repository;

import com.simple_cabinet_medical.Backend.model.PromptTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromptTemplateRepository extends JpaRepository<PromptTemplate, Long> {

    List<PromptTemplate> findAllByClientCreatorId(Long clientCreatorId);
}
