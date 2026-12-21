package com.simple_cabinet_medical.Backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.simple_cabinet_medical.Backend.dto.ClientDto;
import com.simple_cabinet_medical.Backend.dto.ClientRegister;
import com.simple_cabinet_medical.Backend.dto.client.ClientFilterOptions;
import com.simple_cabinet_medical.Backend.dto.client.ClientResponse;
import com.simple_cabinet_medical.Backend.Mapper.Client.ClientMapper;
import com.simple_cabinet_medical.Backend.exception.CustomBadRequestException;
import com.simple_cabinet_medical.Backend.model.*;
import com.simple_cabinet_medical.Backend.repository.ClientConfigRepository;
import com.simple_cabinet_medical.Backend.repository.ClientRepository;
import com.simple_cabinet_medical.Backend.repository.LocalRepository;
import com.simple_cabinet_medical.Backend.repository.ConsultationRepository;
import com.simple_cabinet_medical.Backend.repository.PatientRepository;
import com.simple_cabinet_medical.Backend.repository.UtilisateurRepository;
import com.simple_cabinet_medical.Backend.repository.audit.AuditLogRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
public class ClientService {

    private final String baseUrl;
    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurService utilisateurService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final OTPSerivce otpSerivce;
    private final DefaultTemplateService defaultTemplateService;
    private final LocalRepository localRepository;
    private final GoogleStorageService gcsService;
    private final ObjectMapper objectMapper;
    private final ClientConfigRepository clientConfigRepository;
    private final PromptTemplateService promptTemplateService;
    private final AuditLogRepository auditLogRepository;
    private final PatientRepository patientRepository;
    private final ConsultationRepository consultationRepository;

    public ClientService(ClientRepository clientRepository, ClientMapper clientMapper, UtilisateurRepository utilisateurRepository, UtilisateurService utilisateurService, PasswordEncoder passwordEncoder, EmailService emailService, OTPSerivce otpSerivce, DefaultTemplateService defaultTemplateService, LocalRepository localRepository, GoogleStorageService gcsService, ObjectMapper objectMapper, ClientConfigRepository clientConfigRepository, PromptTemplateService promptTemplateService,
                         AuditLogRepository auditLogRepository,
                         PatientRepository patientRepository,
                         ConsultationRepository consultationRepository,
                         @Value("${logo.bucket-url}") String baseUrl) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurService = utilisateurService;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.otpSerivce = otpSerivce;
        this.defaultTemplateService = defaultTemplateService;
        this.localRepository = localRepository;
        this.gcsService = gcsService;
        this.objectMapper = objectMapper;
        this.clientConfigRepository = clientConfigRepository;
        this.promptTemplateService = promptTemplateService;
        this.auditLogRepository = auditLogRepository;
        this.patientRepository = patientRepository;
        this.consultationRepository = consultationRepository;
        this.baseUrl = baseUrl;
    }

    public ClientDto changeStatus(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        if (client.getStatus().equals(EStatus.INACTIVE)) {
            client.setStatus(EStatus.ACTIVE);
        } else {
            client.setStatus(EStatus.INACTIVE);
        }
        Client client1 = clientRepository.save(client);
        ClientDto clientDto = clientMapper.EntityToDto(client1);
        clientDto.setCouleurActivite(getActivityColor(client1.getIdClient()));
        return clientDto;
    }

    public Client getClientFromClientConfig(ClientConfig clientConfig) {
        return clientConfig.getClient();
    }

    @Transactional
    public String clientRegister(ClientRegister clientReq,String contentType) {
        try {
            if (clientRepository.existsByEmail(clientReq.getEmail())) {;
                throw new IllegalArgumentException("Email déjà utilisé");
            }
            if (clientRepository.existsByTelephone(clientReq.getTelephone())) {
                throw new IllegalArgumentException("Téléphone déjà utilisé");
            }
//            if (contentType != null && !contentType.isEmpty() && !isValidImage(contentType)) {
//                throw new IllegalArgumentException("Type de fichier non autorisé");
//            }
            Client client = new Client();
            if (clientRepository.existsByNomClient(clientReq.getNomClient())) {
                throw new IllegalArgumentException("Nom de l'établissement / Clinique  déjà utilisé(");
            }
            client.setNomClient(clientReq.getNomClient());
//            if (clientRepository.existsByNomClientEnArabe(clientReq.getNomClientEnArabe())) {
//                throw new IllegalArgumentException("Nom de l'établissement / Clinique  déjà utilisé (FR ou AR)");
//            }
            client.setNomClientEnArabe(clientReq.getNomClientEnArabe());
            client.setEmail(clientReq.getEmail());
            client.setTelephone(clientReq.getTelephone());
            if (clientRepository.existsByAdresse(clientReq.getAdresse())) {
                throw new IllegalArgumentException("Adresse déjà utilisée");
            }
            client.setAdresse(clientReq.getAdresse());
            client.setPays(clientReq.getPays());
            client.setVille(clientReq.getVille());
            client.setWilaya(clientReq.getWilaya());
            client.setRue(clientReq.getRue());
            client.setCodePostal(clientReq.getCodePostal());
            client.setSpecialite(clientReq.getSpecialite());
            client.setStatus(EStatus.ACTIVE);
            client.setEmailVerificationStatus(EmailVerificationStatus.VERIFIED);
//            if (file != null && !file.isEmpty()) {
//                String fileName = fileStorageService.storeClientLogo(file, clientReq.getNomClient());
//                client.setImage(fileName);
//            }

//            if (contentType != null && !contentType.isEmpty()) {
//                String url = gcsService.generateUploadUrl(client.getNomClient(),contentType);
//                client.setImage(fileName);
//            }


            Client savedClient = clientRepository.save(client);

            String extension = getImageExtension(contentType);

            String fileName = buildLogoPath(
                    savedClient.getIdClient(),
                    client.getNomClient(),
                    extension
            );
            String path = baseUrl + '/' + fileName;
            ClientConfig config = buildDefaultClientConfig(client,clientReq,path);
            config.setClient(client);

            String url = gcsService.generateUploadUrl(fileName,contentType);
            savedClient.setImage(fileName);
            savedClient.setClientConfig(config);

            clientRepository.save(savedClient);

            promptTemplateService.assignDefaultPromptsToClient(savedClient.getIdClient());

            Local local = buildDefaultLocal(savedClient,clientReq);
            localRepository.save(local);

            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setNom(clientReq.getNom());
            utilisateur.setPrenom(clientReq.getPrenom());
            utilisateur.setClient(savedClient);
            utilisateur.setEmail(clientReq.getEmail());
            utilisateur.setRole(EROLE.MEDECIN_PRINCIPAL);
            utilisateur.setStatus(EStatus.ACTIVE);
            String username = utilisateurService.generateUsername(clientReq.getNom(), clientReq.getPrenom());
            if (utilisateurRepository.existsByNomUtilisateur(username)) {
                throw new IllegalArgumentException("Utilisateur déjà utilisé");
            }
            utilisateur.setNomUtilisateur(username);
            var mdp = utilisateurService.generateRandomPassword(10);
            utilisateur.setMdp(passwordEncoder.encode(mdp));
            utilisateurService.saveUser(utilisateur);
            emailService.sendPasswordAndUserName(utilisateur,mdp);
//            emailService.sendOtpEmail(client.getEmail(), utilisateur.getPrenom(), otpSerivce.createEmailOtpForClient(client.getIdClient(), "Client Email Verification"));
            return url;

        } catch (IllegalArgumentException e) {
            throw new CustomBadRequestException(e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Une erreur est survenue lors de l'enregistrement du client");
        }
    }


    private ClientDto enableClient(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        client.setEmailVerificationStatus(EmailVerificationStatus.VERIFIED);
        client.setStatus(EStatus.ACTIVE);
        Client updatedClient = clientRepository.save(client);

        Utilisateur utilisateur = utilisateurRepository.findUtilisateurByClientIdClient(clientId).orElseThrow();
        String tempPassword = utilisateurService.generateRandomPassword(10);
        utilisateur.setMdp(passwordEncoder.encode(tempPassword));
        utilisateurRepository.save(utilisateur);
        emailService.sendPasswordAndUserName(utilisateur, tempPassword);
        ClientDto clientDto = clientMapper.EntityToDto(updatedClient);
        clientDto.setCouleurActivite(getActivityColor(updatedClient.getIdClient()));
        return clientDto;
    }

    public void deleteClient(Long clientId) {
        gcsService.deleteAllFilesByClient(clientId);
        deleteClientFromDatabase(clientId);
    }

    @Transactional
    public void deleteClientFromDatabase(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new EntityNotFoundException(
                    "Client introuvable : " + clientId
            );
        }

        clientRepository.deleteById(clientId);
    }

    private Local buildDefaultLocal(Client client, ClientRegister clientReq) {
        Local local = new Local();
        local.setClient(client);
        local.setAdresse(clientReq.getAdresse());
        local.setCodePostal(clientReq.getCodePostal());
        local.setPays(clientReq.getPays());
        local.setVille(clientReq.getVille());
        local.setTelephone(clientReq.getTelephone());
        local.setMobile(clientReq.getTelephone());
        local.setClientCreatorId(client.getIdClient());
        local.setClient(client);

        if (clientReq.getLocationMaps() != null) {
            local.setLatitude(clientReq.getLocationMaps().getLatitude());
            local.setLongitude(clientReq.getLocationMaps().getLongitude());
            local.setDisplayName(clientReq.getLocationMaps().getDisplayName());
        }

        local.setNomLocal(clientReq.getNomClient());
        local.setNomLocalEnArabe(clientReq.getNomClientEnArabe());
        local.setStatus(EStatus.ACTIVE);
        return local;
    }

    private ClientConfig buildDefaultClientConfig(Client client,ClientRegister clientDto,String path) {
        ClientConfig config = new ClientConfig();
        config.setHeureDebutTravail(clientDto.getHeureDebut());
        config.setHeureFinTravail(clientDto.getHeureFin());
        config.setDureeRendezVous(clientDto.getDureeRdv());

        config.setUseDefaultMedicament(true);
        config.setUseDefaultForms(true);
        config.setUseDefaultDuree(true);
        config.setUseDefaultPosologie(true);
        config.setUseDefaultMotifs(true);
        config.setUseDefaultConduit(true);
        config.setUseDefaultParClinique(true);
        config.setUseDefaultOptionPatClinique(true);
        String htmlContent = defaultTemplateService.generateTemplateForClient(client,path);
        String headerJson = defaultTemplateService.generateDefaultHeaderJson(client,path);
        config.setHeaderConfigJson(headerJson);
        config.setHtmlContent(htmlContent);
        return config;
    }

    private boolean isValidImage(String contentType) {
        return contentType != null && (contentType.equals("image/png")
                || contentType.equals("image/jpeg")
                || contentType.equals("image/gif"));
    }

    public Boolean checkClientStatus(Long clientId) {
        Client client = clientRepository.findById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));
        return client.getStatus().equals(EStatus.ACTIVE);
    }

    public void generateOtp(String email) {
        emailService.sendOtpEmail(email,
                otpSerivce.createEmailOtpForClient(email, "Client Email Verification"));
    }
//
//    public ClientDto changeLogo(Long id, String contentType) {
//        Client client = clientRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Client not found"));
//        if (contentType != null && !contentType.isEmpty()) {
////            if (!isValidImage(contentType)) {
////                throw new IllegalArgumentException("Type de fichier non autorisé");
////            }
//            String url = gcsService.generateUploadUrl(client.getImage(),contentType);
//            return clientMapper.EntityToDto(client);
//        } else {
//            throw new IllegalArgumentException("Fichier image est vide");
//        }
//    }

    public String changeLogo(Long id, String contentType) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        ClientConfig clientConfig = clientConfigRepository.findClientConfigByClientIdClient(client.getIdClient())
                .orElseThrow(() -> new RuntimeException("ClientConfig not found"));

        if (contentType != null && !contentType.isEmpty()) {
//            if (!isValidImage(imageLogo)) {
//                throw new IllegalArgumentException("Type de fichier non autorisé");
//            }
            String extension = getImageExtension(contentType);
            String fileName = buildLogoPath(
                    client.getIdClient(),
                    client.getNomClient(),
                    extension
            );

            String path = baseUrl + '/' + fileName;
            gcsService.delete(client.getImage());
            updateLogoUrlInHeaderConfig(clientConfig, path);
            return gcsService.generateUploadUrl(fileName,contentType);
        } else {
            throw new IllegalArgumentException("Fichier image est vide");
        }
    }

    private String getImageExtension(String contentType) {

        if (contentType == null) {
            throw new IllegalArgumentException("Content type cannot be null");
        }

        return switch (contentType) {

            case "image/png" -> "png";

            case "image/jpeg" -> "jpg";

            case "image/gif" -> "gif";

            default -> throw new IllegalArgumentException(
                    "Unsupported image type: " + contentType
            );
        };
    }

    private String buildLogoPath(Long clientId, String clientName, String extension) {
        String cleanName = clientName
                .toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9]", "_");

        return String.format("%d/%s_%d_logo.%s", clientId, cleanName, clientId, extension);
    }


    private void updateLogoUrlInHeaderConfig(ClientConfig clientConfig, String newLogoUrl) {
        try {
            Map<String, Object> config = objectMapper.readValue(clientConfig.getHeaderConfigJson(), Map.class);

            Map<String, Object> logoConfig = (Map<String, Object>) config.get("logoConfig");
            logoConfig.put("url", newLogoUrl);

            clientConfig.setHeaderConfigJson(objectMapper.writeValueAsString(config));
            clientConfigRepository.save(clientConfig);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Page<ClientResponse> findAllClient(Pageable pageable, String searchTerm, String activityStatus,
                                              String specialite, String ville, String pays) {
        String normalizedSearch = blankToNull(searchTerm);
        Long searchClientId = parseClientId(normalizedSearch);
        List<Client> matchingClients = clientRepository.findAllForAdminTable(
                blankToNull(specialite),
                blankToNull(ville),
                blankToNull(pays),
                normalizedSearch,
                searchClientId
        );

        List<ClientActivity> filteredClients = matchingClients.stream()
                .map(client -> new ClientActivity(client, getLastActivity(client.getIdClient())))
                .filter(candidate -> activityStatus == null || activityStatus.isBlank()
                        || activityStatus.equalsIgnoreCase(getActivityStatus(candidate.activity())))
                .sorted(Comparator.comparing(ClientActivity::client, clientComparator(pageable)))
                .toList();

        int start = (int) Math.min(pageable.getOffset(), filteredClients.size());
        int end = Math.min(start + pageable.getPageSize(), filteredClients.size());
        List<ClientResponse> content = filteredClients.subList(start, end).stream()
                .map(candidate -> toClientResponse(candidate.client(), candidate.activity()))
                .toList();

        return new PageImpl<>(content, pageable, filteredClients.size());
    }

    public ClientFilterOptions getClientFilterOptions() {
        return new ClientFilterOptions(
                clientRepository.findDistinctSpecialites(),
                clientRepository.findDistinctVilles(),
                clientRepository.findDistinctPays()
        );
    }

    private ClientResponse toClientResponse(Client client, Activity activity) {
        String status = getActivityStatus(activity);
        String contactName = utilisateurRepository
                .findFirstByClientIdClientAndRole(client.getIdClient(), EROLE.MEDECIN_PRINCIPAL)
                .map(user -> (user.getPrenom() + " " + user.getNom()).trim())
                .orElse(null);

        return new ClientResponse(
                client.getIdClient(),
                client.getNomClient(),
                client.getNomClientEnArabe(),
                client.getEmail(),
                client.getContact(),
                client.getAdresse(),
                client.getVille(),
                client.getCodePostal(),
                client.getPays(),
                client.getRue(),
                client.getMobile(),
                client.getTelephone(),
                client.getSite(),
                client.getDescription(),
                client.getImage(),
                client.getStatus(),
                client.getSpecialite(),
                client.getEmailVerificationStatus(),
                client.getDateCreation(),
                activityColor(status),
                status,
                activity == null ? null : activity.timestamp(),
                activity == null ? "Aucune activité enregistrée" : activity.label(),
                contactName,
                patientRepository.countByClientCreatorId(client.getIdClient()),
                consultationRepository.countByClientCreatorId(client.getIdClient()).orElse(0L)
        );
    }

    private Activity getLastActivity(Long clientId) {
        Optional<AuditLog> login = auditLogRepository
                .findFirstByClientIdAndActionTypeAndSuccessOrderByTimestampDesc(
                        clientId, AuditLog.ActionType.CONNEXION, true);

        Optional<AuditLog> lastAction = login.isPresent()
                ? login
                : auditLogRepository
                        .findFirstByClientIdAndEntityTypeIgnoreCaseAndActionTypeAndSuccessOrderByTimestampDesc(
                                clientId, "patients", AuditLog.ActionType.LECTURE, true);

        return lastAction.map(log -> new Activity(
                log.getTimestamp(),
                log.getActionType() == AuditLog.ActionType.CONNEXION
                        ? "Connexion"
                        : "Lecture d'un patient"
        )).orElse(null);
    }

    private String getActivityStatus(Activity activity) {
        if (activity == null || activity.timestamp() == null) {
            return "DISCONNECTED";
        }

        Instant now = Instant.now();
        Instant lastActivity = activity.timestamp();
        if (!lastActivity.isBefore(now.minus(Duration.ofDays(3)))) {
            return "ACTIVE";
        }
        if (!lastActivity.isBefore(now.minus(Duration.ofDays(7)))) {
            return "INACTIVE";
        }
        if (!lastActivity.isBefore(now.minus(Duration.ofDays(30)))) {
            return "DORMANT";
        }
        return "DISCONNECTED";
    }

    private String activityColor(String status) {
        return switch (status) {
            case "ACTIVE" -> "green";
            case "INACTIVE" -> "orange";
            case "DORMANT" -> "red";
            default -> "gray";
        };
    }

    private Comparator<Client> clientComparator(Pageable pageable) {
        boolean ascending = pageable.getSort().getOrderFor("dateCreation") != null
                && pageable.getSort().getOrderFor("dateCreation").isAscending();
        return Comparator.comparing(
                Client::getDateCreation,
                ascending
                        ? Comparator.nullsLast(Comparator.naturalOrder())
                        : Comparator.nullsLast(Comparator.reverseOrder())
        );
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private Long parseClientId(String searchTerm) {
        if (searchTerm == null || !searchTerm.matches("\\d+")) {
            return null;
        }
        try {
            return Long.parseLong(searchTerm);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private String getActivityColor(Long clientId) {
        return activityColor(getActivityStatus(getLastActivity(clientId)));
    }

    private record Activity(Instant timestamp, String label) {
    }

    private record ClientActivity(Client client, Activity activity) {
    }
}
