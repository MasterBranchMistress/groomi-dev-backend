
package org.groomi.groomidevbackend.dashboard;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.dashboard.dto.load_user_dashboard.LoadUserDashboardResponse;
import org.groomi.groomidevbackend.dashboard.dto.read.ReadUserRequest;
import org.groomi.groomidevbackend.dashboard.dto.read.ReadUserResponse;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateUserRequest;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateUserResponse;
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
                    userDashboardData.getPhoneNumber(),
                    userDashboardData.getPhotoUrl(),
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
                userDashboardData.getPhoneNumber(),
                userDashboardData.getPhotoUrl(),
                businessGroup.getId(),
                business.getId(),
                businessGroup.getName(),
                business.getName(),
                member.getUserType(),
                userDashboardData.getEmailVerified()
        );
    }

    public ReadUserResponse readUser(UUID userId, String token) {
        UUID groomerId = jwtService.extractUserId(token);
        var groomerMembership = businessMembersRepository.findByUserId(groomerId).orElseThrow();
        var userData = userDashboardRepository.findById(userId).orElseThrow();
        var userMembership = businessMembersRepository.findByUserId(userData.getId()).orElseThrow();
        if (!userMembership.getBusinessGroupId().equals(groomerMembership.getBusinessGroupId())) {
            throw new RuntimeException("User is not allowed to view this user.");
        }
        var business = businessesRepository.findFirstByBusinessGroupId(userMembership.getBusinessGroupId()).orElseThrow();
        var group = businessGroupsRepository.findById(userMembership.getBusinessGroupId()).orElseThrow();
        return new ReadUserResponse(
                userData.getId(),
                userData.getFirstName(),
                userData.getLastName(),
                userData.getEmail(),
                userData.getPhoneNumber(),
                userData.getPhotoUrl(),
                userMembership.getBusinessGroupId(),
                business.getBusinessGroupId(),
                group.getName(),
                business.getName(),
                userMembership.getUserType());
    }

    public UpdateUserResponse updateUser(UpdateUserRequest request) {

        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());

        var groomerMembership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow();

        var userData = userDashboardRepository
                .findById(request.getUserId())
                .orElseThrow(AccountDoesNotExistException::new);

        var userMembership = businessMembersRepository
                .findByUserId(userData.getId())
                .orElseThrow();

        // Verify both users belong to the same business group
        if (!userMembership.getBusinessGroupId()
                .equals(groomerMembership.getBusinessGroupId())) {
            throw new RuntimeException("User is not allowed to update this user.");
        }

        // Employees cannot update users
        if (groomerMembership.getUserType() == UserType.EMPLOYEE) {
            throw new RuntimeException("User cannot update users at this time.");
        }

        // Managers cannot update owners or other managers
        if (groomerMembership.getUserType() == UserType.MANAGER
                && userMembership.getUserType() != UserType.EMPLOYEE) {
            throw new RuntimeException("Manager cannot update this user.");
        }

        // Update user information
        userData.setFirstName(request.getFirstName());
        userData.setLastName(request.getLastName());
        userData.setEmail(request.getEmail());
        userData.setPhoneNumber(request.getPhoneNumber());
        userData.setPhotoUrl(request.getPhotoUrl());

        userDashboardRepository.save(userData);

        return new UpdateUserResponse(
                "Successfully updated user"
        );
    }
}
