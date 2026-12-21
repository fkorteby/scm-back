package com.simple_cabinet_medical.Backend.dto.client;

import java.util.List;

public record ClientFilterOptions(
        List<String> specialites,
        List<String> villes,
        List<String> pays
) {
}
