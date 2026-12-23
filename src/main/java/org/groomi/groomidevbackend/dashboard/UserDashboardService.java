
package org.groomi.groomidevbackend.dashboard;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.dashboard.dto.load_user_dashboard.LoadUserDashboardResponse;
import org.groomi.groomidevbackend.dashboard.exception_handlers.load_user_profile.AccountDoesNotExistException;
import org.groomi.groomidevbackend.database.business.repository.*;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserDashboardService {

    private final UserDashboardRepository userDashboardRepository;
    private final BusinessMembersRepository businessMembersRepository;
    private final BusinessesRepository businessesRepository;
    private final BusinessGroupsRepository businessGroupsRepository;
    private final JwtService jwtService;

    public UserDashboardService(
            UserDashboardRepository userDashboardRepository,
            BusinessMembersRepository businessMembersRepository,
            BusinessesRepository businessesRepository,
            BusinessGroupsRepository businessGroupsRepository,
            JwtService jwtService
    ) {
        this.userDashboardRepository = userDashboardRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.businessesRepository = businessesRepository;
        this.businessGroupsRepository = businessGroupsRepository;
        this.jwtService = jwtService;
    }

    public LoadUserDashboardResponse loadUserDashboard(String token) {

        UUID userId = jwtService.extractUserId(token);

        UserDashboard userDashboardData = userDashboardRepository.findById(userId)
                .orElseThrow(AccountDoesNotExistException::new);

        var membership = businessMembersRepository.findByUserId(userId);

        if (membership.isEmpty()) {
            return new LoadUserDashboardResponse(
                    userDashboardData.getFirstName(),
                    userDashboardData.getLastName(),
                    userDashboardData.getEmail(),
                    null,
                    null,
                    null,
                    null,
                    UserType.NEEDS_ONBOARDING,
                    userDashboardData.getEmailVerified() //TODO: Implement a one time onboarding sequence
            );
        }

        var member = membership.get();

        var business = businessesRepository
                .findFirstByBusinessGroupId(member.getBusinessGroupId())
                .orElseThrow();

        var businessGroup = businessGroupsRepository
                .findById(member.getBusinessGroupId())
                .orElseThrow();

        return new LoadUserDashboardResponse(
                userDashboardData.getFirstName(),
                userDashboardData.getLastName(),
                userDashboardData.getEmail(),
                businessGroup.getId(),
                business.getId(),
                businessGroup.getName(),
                business.getName(),
                member.getUserType(),
                userDashboardData.getEmailVerified()
        );
    }
}
