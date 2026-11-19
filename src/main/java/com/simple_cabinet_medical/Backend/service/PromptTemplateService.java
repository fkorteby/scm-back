package com.simple_cabinet_medical.Backend.service;

import com.simple_cabinet_medical.Backend.model.PromptTemplate;
import com.simple_cabinet_medical.Backend.repository.PromptTemplateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PromptTemplateService {

    private static final String AVAILABLE_VARIABLES =
            "\n\n{{PATIENT}} {{CONSULTATION}} {{HISTORIQUE}}";

    private final PromptTemplateRepository promptTemplateRepository;

    public PromptTemplateService(PromptTemplateRepository promptTemplateRepository) {
        this.promptTemplateRepository = promptTemplateRepository;
    }

    @Transactional
    public List<PromptTemplate> assignDefaultPromptsToClient(Long clientCreatorId) {
        List<PromptTemplate> prompts = List.of(
                defaultPrompt("Analyse d'un cas clinique",
                        "Analyse ce cas clinique et propose les hypothèses diagnostiques les plus probables."),
                defaultPrompt("Diagnostic différentiel",
                        "Quels sont les diagnostics différentiels à évoquer devant ces symptômes ?"),
                defaultPrompt("Vérification d'une ordonnance",
                        "Vérifie cette ordonnance : posologies, interactions médicamenteuses, contre-indications et effets indésirables."),
                defaultPrompt("Recommandations thérapeutiques",
                        "Quelle est la prise en charge recommandée pour cette pathologie selon les recommandations médicales actuelles ?"),
                defaultPrompt("Interprétation des examens biologiques",
                        "Interprète ces résultats biologiques en tenant compte de l'âge, du sexe et du contexte clinique du patient."),
                defaultPrompt("Évaluation de l'urgence médicale",
                        "Évalue la gravité de ce tableau clinique et identifie les signes nécessitant une prise en charge urgente.")
        );

        prompts.forEach(prompt -> prompt.setClientCreatorId(clientCreatorId));
        return promptTemplateRepository.saveAll(prompts);
    }

    private PromptTemplate defaultPrompt(String name, String content) {
        PromptTemplate prompt = new PromptTemplate();
        prompt.setName(name);
        prompt.setContent(content + AVAILABLE_VARIABLES);
        return prompt;
    }

    @Transactional
    public PromptTemplate create(PromptTemplate promptTemplate) {
        return promptTemplateRepository.save(promptTemplate);
    }

    @Transactional
    public PromptTemplate update(Long id, PromptTemplate promptTemplate) {
        PromptTemplate existingTemplate = promptTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prompt template non trouvé avec l'ID : " + id));

        existingTemplate.setName(promptTemplate.getName());
        existingTemplate.setContent(promptTemplate.getContent());

        return promptTemplateRepository.save(existingTemplate);
    }

    @Transactional
    public void delete(Long id) {
        if (!promptTemplateRepository.existsById(id)) {
            throw new RuntimeException("Prompt template non trouvé avec l'ID : " + id);
        }
        promptTemplateRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<PromptTemplate> getAllByClientCreatorId(Long clientCreatorId) {
        return promptTemplateRepository.findAllByClientCreatorId(clientCreatorId);
    }
}
