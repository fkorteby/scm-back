package com.simple_cabinet_medical.Backend.controller;

import com.simple_cabinet_medical.Backend.model.PromptTemplate;
import com.simple_cabinet_medical.Backend.service.PromptTemplateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/prompt-templates")
public class PromptTemplateController {

    private final PromptTemplateService promptTemplateService;

    public PromptTemplateController(PromptTemplateService promptTemplateService) {
        this.promptTemplateService = promptTemplateService;
    }

    @PostMapping
    public ResponseEntity<PromptTemplate> create(@RequestBody PromptTemplate promptTemplate) {
        return new ResponseEntity<>(promptTemplateService.create(promptTemplate), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PromptTemplate> update(
            @PathVariable Long id,
            @RequestBody PromptTemplate promptTemplate) {
        return ResponseEntity.ok(promptTemplateService.update(id, promptTemplate));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        promptTemplateService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/client/{clientCreatorId}")
    public ResponseEntity<List<PromptTemplate>> getAllByClientCreatorId(
            @PathVariable Long clientCreatorId) {
        return ResponseEntity.ok(promptTemplateService.getAllByClientCreatorId(clientCreatorId));
    }
}
