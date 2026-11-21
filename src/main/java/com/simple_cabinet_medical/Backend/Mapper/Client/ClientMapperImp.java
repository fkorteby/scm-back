package com.simple_cabinet_medical.Backend.Mapper.Client;

import com.simple_cabinet_medical.Backend.dto.ClientDto;
import com.simple_cabinet_medical.Backend.model.Client;
import com.simple_cabinet_medical.Backend.model.DocumentPrintMode;
import org.springframework.stereotype.Component;

@Component
public class ClientMapperImp implements ClientMapper {
    @Override
    public ClientDto EntityToDto(Client client) {
        ClientDto clientDto = new ClientDto();
        clientDto.setIdClient(client.getIdClient());
        clientDto.setNomClient(client.getNomClient());
        clientDto.setAdresse(client.getAdresse());
        clientDto.setDocumentPrintMode(
                client.getClientConfig() != null
                        ? client.getClientConfig().getDocumentPrintMode()
                        : DocumentPrintMode.PRINT
        );
        return clientDto;
    }
}
