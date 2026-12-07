package org.groomi.groomidevbackend.database.services.dto.read_service;

import org.groomi.groomidevbackend.database.services.repository.GroomingService;

import java.util.List;

public record ReadAllServicesResponse(List<ReadServiceResponse> services) {
}
