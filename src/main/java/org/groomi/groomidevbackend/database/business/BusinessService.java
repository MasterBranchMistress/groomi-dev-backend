package org.groomi.groomidevbackend.database.business;

import jakarta.transaction.Transactional;
import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.dashboard.UserDashboardRepository;
import org.groomi.groomidevbackend.dashboard.exception_handlers.load_user_profile.AccountDoesNotExistException;
import org.groomi.groomidevbackend.database.appointments.repository.AppointmentRepository;
import org.groomi.groomidevbackend.database.business.dto.create.CreateBusinessRequest;
import org.groomi.groomidevbackend.database.business.dto.create.CreateBusinessResponse;
import org.groomi.groomidevbackend.database.business.dto.delete.DeleteBusinessRequest;
import org.groomi.groomidevbackend.database.business.dto.delete.DeleteBusinessResponse;
import org.groomi.groomidevbackend.database.business.dto.read.*;
import org.groomi.groomidevbackend.database.business.dto.update.UpdateBusinessRequest;
import org.groomi.groomidevbackend.database.business.dto.update.UpdateBusinessResponse;
import org.groomi.groomidevbackend.database.business.repository.*;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
public class BusinessService {
    private final BusinessMembersRepository businessMembersRepository;
    private final UserDashboardRepository userDashboardRepository;
    private final BusinessesRepository businessesRepository;
    private final AppointmentRepository appointmentRepository;
    private final JwtService jwtService;


    public BusinessService(
            BusinessMembersRepository businessMembersRepository,
            BusinessGroupsRepository businessGroupsRepository,
            UserDashboardRepository userDashboardRepository,
            BusinessesRepository businessesRepository,
            AppointmentRepository appointmentRepository,
            JwtService jwtService
    ) {
        this.businessMembersRepository = businessMembersRepository;
        this.userDashboardRepository = userDashboardRepository;
        this.businessesRepository = businessesRepository;
        this.appointmentRepository =  appointmentRepository;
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

        if (!membership.getBusinessGroupId().equals(request.getBusinessGroupId())) {
            throw new RuntimeException("User is not able to view employees of this business.");
        }

        var businessMembers = businessMembersRepository
                .findAllByBusinessGroupId(request.getBusinessGroupId());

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
                            user.getPhotoUrl(),
                            member.getUserType()
                    );
                })
                .toList();
        return new ReadBusinessMembersResponse(
                "Business members retrieved successfully.",
                groomerList
        );
    }

    public ReadAllBusinessesResponse readAllBusinesses(
            ReadAllBusinessesRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );

        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );

        if (!membership.getBusinessGroupId().equals(request.getBusinessGroupId())) {
            throw new RuntimeException("User is not allowed to view users in this business group");
        }
        if (membership.getUserType().equals(UserType.EMPLOYEE)) {
            throw new RuntimeException("This user cannot view businesses at this time");
        }
        var businesses = businessesRepository.findAllByBusinessGroupId(request.getBusinessGroupId())
                .stream().map(business -> new ReadBusinessResponse(
                        business.getId(),
                        business.getBusinessGroupId(),
                        business.getName(),
                        business.getEmail(),
                        business.getPhone(),
                        business.getAddressLine1(),
                        business.getAddressLine2(),
                        business.getCity(),
                        business.getState(),
                        business.getPostalCode(),
                        business.getCountry(),
                        business.getBusinessLogo(),
                        null
                )).toList();

        return new ReadAllBusinessesResponse(businesses);
    }

    public ReadBusinessResponse readBusiness(
            ReadBusinessRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );

        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        var business = businessesRepository.findById(request.getBusinessId()).orElseThrow();

        if (!business.getBusinessGroupId().equals(membership.getBusinessGroupId())) {
            throw new RuntimeException("User is not allowed to view this business.");
        }
        var businessMembers = businessMembersRepository.findAllByBusinessId(business.getId());
        var memberList = businessMembers.stream().map(
                member -> {
                    var user = userDashboardRepository.findById(member.getUserId()).orElseThrow();
                    return new BusinessMemberDropdownOption(
                            member.getId(),
                            user.getId(),
                            user.getFirstName(),
                            user.getLastName(),
                            user.getPhotoUrl(),
                            member.getUserType()
                    );
                }
        ).toList();

        return new ReadBusinessResponse(
                business.getId(),
                business.getBusinessGroupId(),
                business.getName(),
                business.getEmail(),
                business.getPhone(),
                business.getAddressLine1(),
                business.getAddressLine2(),
                business.getCity(),
                business.getState(),
                business.getPostalCode(),
                business.getCountry(),
                business.getBusinessLogo(),
                Optional.of(memberList)
        );
    }

    public CreateBusinessResponse createBusiness(
            CreateBusinessRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );

        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        var userRole = membership.getUserType();
        if (!userRole.equals(UserType.OWNER)) {
            throw new RuntimeException("This user cannot create a business at this time.");
        }

        BusinessMembers newMembership = new BusinessMembers();
        Businesses business = new Businesses();
        business.setBusinessGroupId(membership.getBusinessGroupId());
        business.setName(request.getName());
        business.setEmail(request.getEmail());
        business.setPhone(request.getPhoneNumber());
        business.setAddressLine1(request.getAddressLine1());
        business.setAddressLine2(request.getAddressLine2());
        business.setCity(request.getCity());
        business.setState(request.getState());
        business.setPostalCode(request.getPostalCode());
        business.setCountry(request.getCountry());
        business.setBusinessLogo(request.getBusinessLogo());
        business.setCreatedAt(OffsetDateTime.now());
        business.setUpdatedAt(OffsetDateTime.now());
        newMembership.setUserId(groomerId);
        newMembership.setBusinessId(business.getId());
        newMembership.setBusinessGroupId(membership.getBusinessGroupId());
        newMembership.setEmail(request.getEmail());
        newMembership.setUserType(UserType.OWNER);
        newMembership.setCreatedAt(OffsetDateTime.now());
        newMembership.setUpdatedAt(OffsetDateTime.now());

        businessesRepository.save(business);
        businessMembersRepository.save(newMembership);
        return new CreateBusinessResponse("Business Created Successfully.");
    }

    public UpdateBusinessResponse updateBusiness(
            UpdateBusinessRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );

        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        var business = businessesRepository.findById(request.getBusinessId()).orElseThrow();

        if (!business.getBusinessGroupId().equals(membership.getBusinessGroupId())) {
            throw new RuntimeException("User is not allowed to view this business.");
        }
        var notAllowedToUpdateBusiness = !membership.getUserType().equals(UserType.OWNER);
        if (notAllowedToUpdateBusiness) {
            throw new RuntimeException("User is not allowed to alter businesses.");
        }
        business.setBusinessGroupId(request.getBusinessGroupId());
        business.setName(request.getName());
        business.setEmail(request.getEmail());
        business.setPhone(request.getPhoneNumber());
        business.setAddressLine1(request.getAddressLine1());
        business.setAddressLine2(request.getAddressLine2());
        business.setCity(request.getCity());
        business.setState(request.getState());
        business.setPostalCode(request.getPostalCode());
        business.setCountry(request.getCountry());
        business.setBusinessLogo(request.getBusinessLogo());
        business.setUpdatedAt(OffsetDateTime.now());
        businessesRepository.save(business);
        return new UpdateBusinessResponse("Business successfully updated.");
    }

    @Transactional
    public DeleteBusinessResponse deleteBusiness(
            DeleteBusinessRequest request
    ) {
        var groomerId = jwtService.extractUserId(
                request.getGroomerToken()
        );

        var membership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() ->
                        new RuntimeException("Business membership not found.")
                );
        var business = businessesRepository.findById(request.getBusinessId()).orElseThrow();

        if (!business.getBusinessGroupId().equals(membership.getBusinessGroupId())) {
            throw new RuntimeException("User is not allowed to view this business.");
        }
        if (!membership.getUserType().equals(UserType.OWNER)) {
            throw new RuntimeException("User is not allowed to delete this business.");
        }
        var appointments = appointmentRepository.findAllByBusinessId(request.getBusinessId());
        appointmentRepository.deleteAll(appointments);
        var businessMembers =  businessMembersRepository.findAllByBusinessId(request.getBusinessId());
        businessMembersRepository.deleteAll(businessMembers);
        businessesRepository.deleteById(request.getBusinessId());
        return new DeleteBusinessResponse("Business successfully deleted.");
    }
}

