package org.groomi.groomidevbackend.database.business;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.dashboard.UserDashboardRepository;
import org.groomi.groomidevbackend.dashboard.exception_handlers.load_user_profile.AccountDoesNotExistException;
import org.groomi.groomidevbackend.database.business.dto.read.BusinessMemberDropdownOption;
import org.groomi.groomidevbackend.database.business.dto.read.ReadBusinessMembersRequest;
import org.groomi.groomidevbackend.database.business.dto.read.ReadBusinessMembersResponse;
import org.groomi.groomidevbackend.database.business.repository.BusinessGroupsRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembersRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessesRepository;
import org.groomi.groomidevbackend.database.business.repository.UserType;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BusinessService {
    private final BusinessMembersRepository businessMembersRepository;
    private final UserDashboardRepository userDashboardRepository;
    private final JwtService jwtService;


    public BusinessService(
            BusinessMembersRepository businessMembersRepository,
            BusinessGroupsRepository businessGroupsRepository,
            UserDashboardRepository userDashboardRepository,
            BusinessesRepository businessesRepository,
            JwtService jwtService
    ) {
        this.businessMembersRepository = businessMembersRepository;
        this.userDashboardRepository = userDashboardRepository;
        this.jwtService = jwtService;
    }

    public ReadBusinessMembersResponse readBusinessMembers(
            ReadBusinessMembersRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );

        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );

        if (membership.getUserType().equals(UserType.EMPLOYEE)) {
            throw new RuntimeException(
                    "Employees cannot assign groomers."
            );
        }

        var businessMembers = businessMembersRepository
                .findAllByBusinessGroupId(membership.getBusinessGroupId());

        var groomerList = businessMembers.stream()
                .map(member -> {
                    var user = userDashboardRepository.findById(
                            member.getUserId()
                    ).orElseThrow(AccountDoesNotExistException::new);

                    return new BusinessMemberDropdownOption(
                            member.getId(),
                            user.getId(),
                            user.getFirstName(),
                            user.getLastName(),
                            member.getUserType()
                    );
                })
                .toList();
        return new ReadBusinessMembersResponse(
                "Business members retrieved successfully.",
                groomerList
        );
    }

}

