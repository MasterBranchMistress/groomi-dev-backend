package org.groomi.groomidevbackend.dashboard.dto.load_user_dashboard;

import org.groomi.groomidevbackend.dashboard.enums.DashboardType;
import org.groomi.groomidevbackend.database.business.repository.UserType;

import java.util.UUID;

public record LoadUserDashboardResponse(
        String firstName,
        String lastName,
        String email,
        UUID businessGroupId,
        UUID businessId,
        String businessGroupName,
        String businessName,
        UserType userType,
        Boolean emailVerified
) {
}