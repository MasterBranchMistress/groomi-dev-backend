package org.groomi.groomidevbackend.database.business.dto.read;

import org.groomi.groomidevbackend.dashboard.dto.load_user_dashboard.LoadUserDashboardResponse;
import org.groomi.groomidevbackend.database.business.repository.UserType;

import java.util.List;
import java.util.UUID;

public record ReadBusinessMembersResponse(
        String message,
        List<BusinessMemberDropdownOption> groomerList
) {
}
