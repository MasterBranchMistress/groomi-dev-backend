
package org.groomi.groomidevbackend.dashboard;

import jakarta.transaction.Transactional;
import org.groomi.groomidevbackend.auth.email_service.EmailService;
import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.auth.token_generator.token_types.TokenType;
import org.groomi.groomidevbackend.dashboard.dto.appearance.ChangeAppearanceRequest;
import org.groomi.groomidevbackend.dashboard.dto.appearance.ChangeAppearanceResponse;
import org.groomi.groomidevbackend.dashboard.dto.create.CreateUserRequest;
import org.groomi.groomidevbackend.dashboard.dto.create.CreateUserResponse;
import org.groomi.groomidevbackend.dashboard.dto.delete.DeleteUserRequest;
import org.groomi.groomidevbackend.dashboard.dto.delete.DeleteUserResponse;
import org.groomi.groomidevbackend.dashboard.dto.load_user_dashboard.LoadUserDashboardResponse;
import org.groomi.groomidevbackend.dashboard.dto.read.ReadUserResponse;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateEmployeeRequest;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateEmployeeResponse;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateUserRequest;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateUserResponse;
import org.groomi.groomidevbackend.dashboard.exception_handlers.load_user_profile.AccountDoesNotExistException;
import org.groomi.groomidevbackend.database.appointments.repository.AppointmentRepository;
import org.groomi.groomidevbackend.database.business.repository.*;
import org.groomi.groomidevbackend.notifications.NotificationService;
import org.groomi.groomidevbackend.notifications.enums.NotificationType;
import org.groomi.groomidevbackend.notifications.enums.ReferenceType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
public class UserDashboardService {

    private final UserDashboardRepository userDashboardRepository;
    private final BusinessMembersRepository businessMembersRepository;
    private final BusinessesRepository businessesRepository;
    private final BusinessGroupsRepository businessGroupsRepository;
    private final AppointmentRepository appointmentRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;
    private final JwtService jwtService;

    public UserDashboardService(
            UserDashboardRepository userDashboardRepository,
            BusinessMembersRepository businessMembersRepository,
            BusinessesRepository businessesRepository,
            BusinessGroupsRepository businessGroupsRepository,
            AppointmentRepository appointmentRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder,
            NotificationService notificationService,
            JwtService jwtService
    ) {
        this.userDashboardRepository = userDashboardRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.businessesRepository = businessesRepository;
        this.businessGroupsRepository = businessGroupsRepository;
        this.appointmentRepository = appointmentRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
        this.jwtService = jwtService;
    }

    public LoadUserDashboardResponse loadUserDashboard(String token) {

        UUID userId = jwtService.extractUserId(token);

        UserDashboard userDashboardData = userDashboardRepository.findById(userId)
                .orElseThrow(AccountDoesNotExistException::new);

        var membership = businessMembersRepository.findByUserId(userId);

        if (membership.isEmpty()) {
            return new LoadUserDashboardResponse(
                    userDashboardData.getId(),
                    userDashboardData.getFirstName(),
                    userDashboardData.getLastName(),
                    userDashboardData.getEmail(),
                    userDashboardData.getPhoneNumber(),
                    userDashboardData.getPhotoUrl(),
                    null,
                    null,
                    null,
                    null,
                    userDashboardData.getThemePreference(),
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
                userDashboardData.getId(),
                userDashboardData.getFirstName(),
                userDashboardData.getLastName(),
                userDashboardData.getEmail(),
                userDashboardData.getPhoneNumber(),
                userDashboardData.getPhotoUrl(),
                businessGroup.getId(),
                business.getId(),
                businessGroup.getName(),
                business.getName(),
                userDashboardData.getThemePreference(),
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
        var business = businessesRepository.findByIdAndBusinessGroupId(userMembership.getBusinessId(), userMembership.getBusinessGroupId()).orElseThrow();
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
                userData.getThemePreference(),
                userMembership.getUserType());
    }

    public UpdateUserResponse updateUser(UpdateUserRequest request) {

        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());

        var groomerMembership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow();

        var userData = userDashboardRepository
                .findById(groomerMembership.getUserId())
                .orElseThrow(AccountDoesNotExistException::new);

        System.out.println("USER DATA: " + userData);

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

        System.out.println("USER DATA UPDATED: " + userData);

        userDashboardRepository.save(userData);

        return new UpdateUserResponse(
                "Successfully updated user"
        );
    }

    @Transactional
    public UpdateEmployeeResponse updateEmployee(UpdateEmployeeRequest request) {
        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
        var groomerMembership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow();

        var employeeData = userDashboardRepository
                .findById(request.getEmployeeId())
                .orElseThrow(AccountDoesNotExistException::new);

        var userMembership = businessMembersRepository
                .findByUserId(employeeData.getId())
                .orElseThrow(() -> new RuntimeException("Employee membership not found."));

        if (!Objects.equals(
                userMembership.getBusinessGroupId(),
                groomerMembership.getBusinessGroupId()
        )) {
            throw new RuntimeException("User is not allowed to update this user.");
        }

        if (groomerMembership.getUserType() == UserType.EMPLOYEE) {
            throw new RuntimeException("User cannot update employees at this time.");
        }

        // Managers cannot update owners or other managers
        if (groomerMembership.getUserType() == UserType.MANAGER
                && userMembership.getUserType() != UserType.EMPLOYEE) {

            throw new RuntimeException("Manager cannot update this employee.");
        }

        boolean emailChanged = !employeeData.getEmail()
                .equalsIgnoreCase(request.getEmail());

        employeeData.setFirstName(request.getFirstName());
        employeeData.setLastName(request.getLastName());
        employeeData.setEmail(request.getEmail());
        employeeData.setPhoneNumber(request.getPhoneNumber());

        userMembership.setBusinessGroupId(groomerMembership.getBusinessGroupId());
        userMembership.setBusinessId(request.getBusinessId());
        userMembership.setUserType(request.getUserType());
        userMembership.setUserId(employeeData.getId());
        userMembership.setEmail(request.getEmail());
        userMembership.setUpdatedAt(OffsetDateTime.now());

        // Handle email changes
        if (emailChanged) {

            employeeData.setEmailVerified(false);

            String token = jwtService.generateToken(
                    employeeData,
                    TokenType.VERIFY_ACCOUNT
            );

            assert token != null;

            emailService.sendRegisterNewAccountEmail(
                    "masterbranchmistress@gmail.com", //TODO: AWS sucks.
                    employeeData.getFirstName(),
                    "http://localhost:8080/auth/verify-new-account?token=" + token
            );
        }
        notificationService.createNotification(
                employeeData.getId(),
                userMembership.getBusinessId(),
                employeeData.getId(),
                "Your Account has been Updated.",
                "Your account has been updated by a manager at " + businessesRepository.findByIdAndBusinessGroupId(userMembership.getBusinessId(), userMembership.getBusinessGroupId()).orElseThrow().getName(),
                NotificationType.BUSINESS_UPDATE,
                ReferenceType.BUSINESS
        );
        userDashboardRepository.save(employeeData);
        businessMembersRepository.save(userMembership);
        return new UpdateEmployeeResponse(
                "Successfully updated employee"
        );
    }


    @Transactional
    public CreateUserResponse createUser(CreateUserRequest request) {
        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
        var groomerMembership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow();
        // Authorization
        if (groomerMembership.getUserType() == UserType.EMPLOYEE) {
            throw new RuntimeException("Employees cannot create users.");
        }
        if (request.getUserType() == UserType.OWNER) {
            throw new RuntimeException("Owner accounts cannot be created this way.");
        }
        if (groomerMembership.getUserType() == UserType.MANAGER
                && request.getUserType() != UserType.EMPLOYEE) {
            throw new RuntimeException("Managers can only create employees.");
        }
        // Validate destination branch
        var business = businessesRepository
                .findByIdAndBusinessGroupId(
                        request.getBusinessId(),
                        groomerMembership.getBusinessGroupId()
                )
                .orElseThrow();
        // Check for existing account
        if (userDashboardRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("An account with this email already exists.");
        }
        // Create user
        var newUser = new UserDashboard();
        newUser.setFirstName(request.getFirstName());
        newUser.setLastName(request.getLastName());
        newUser.setEmail(request.getEmail());
        newUser.setPhoneNumber(request.getPhoneNumber());
        newUser.setPhotoUrl(request.getPhotoUrl());
        newUser.setPasswordHash(passwordEncoder.encode(new SecureRandom().toString()));
        newUser.setEmailVerified(true);
        newUser.setCreatedAt(Instant.now());
        newUser.setUpdatedAt(Instant.now());
        var savedUser = userDashboardRepository.save(newUser);
        // Create business membership
        var newUserBusinessMembership = new BusinessMembers();
        newUserBusinessMembership.setUserType(request.getUserType());
        newUserBusinessMembership.setEmail(savedUser.getEmail());
        newUserBusinessMembership.setUserId(savedUser.getId());
        newUserBusinessMembership.setBusinessGroupId(business.getBusinessGroupId());
        newUserBusinessMembership.setBusinessId(business.getId());
        newUserBusinessMembership.setCreatedAt(OffsetDateTime.now());
        newUserBusinessMembership.setUpdatedAt(OffsetDateTime.now());
        businessMembersRepository.save(newUserBusinessMembership);
        // Generate account verification token
        String token = jwtService.generateToken(
                savedUser,
                TokenType.PASSWORD_RESET
        );
        if (token == null) {
            throw new RuntimeException("Unable to generate verification token.");
        }
        emailService.sendPasswordResetEmail(
                "masterbranchmistress@gmail.com", //TODO: Replace with savedUser.getEmail(), when out of SES sandbox
                savedUser.getFirstName(),
                "http://localhost:8080/auth/verify-reset-password-token?token=" + token
        );
        notificationService.createNotification(
                savedUser.getId(),
                newUserBusinessMembership.getBusinessId(),
                savedUser.getId(),
                "Welcome to " + business.getName() + "!",
                "You've been added to " + business.getName() + " by your business manager." +
                        " You're all set to get started!",
                NotificationType.WELCOME,
                ReferenceType.BUSINESS
        );

        return new CreateUserResponse(
                "Successfully created user."
        );
    }

    @Transactional
    public DeleteUserResponse deleteUser(DeleteUserRequest request) {

        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());

        // Find requesting user's membership
        var groomerMembership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() -> new RuntimeException("User membership not found."));

        // Authorization
        if (groomerMembership.getUserType() == UserType.EMPLOYEE) {
            throw new RuntimeException("Employees cannot delete users.");
        }

        // Prevent self-removal
        if (groomerId.equals(request.getUserId())) {
            throw new RuntimeException("You cannot remove yourself.");
        }

        // Find target within the requester's business group
        var targetMembership = businessMembersRepository
                .findByUserId(
                        request.getUserId()
                )
                .orElseThrow();

        if (!groomerMembership.getBusinessGroupId().equals(targetMembership.getBusinessGroupId())) {
            throw new RuntimeException("User does not belong to this business.");
        }
        // Prevent owner removal
        if (targetMembership.getUserType() == UserType.OWNER) {
            throw new RuntimeException("Owner accounts cannot be removed this way.");
        }

        // Managers can only remove employees
        if (groomerMembership.getUserType() == UserType.MANAGER
                && targetMembership.getUserType() != UserType.EMPLOYEE) {
            throw new RuntimeException("Managers can only remove employees.");
        }
        notificationService.createNotification(
                targetMembership.getUserId(),
                targetMembership.getBusinessId(),
                targetMembership.getId(),
                "Business Access Updated.",
                "Your membership with " + businessesRepository.findByIdAndBusinessGroupId(targetMembership.getBusinessId(), targetMembership.getBusinessGroupId()).orElseThrow().getName() +
                        " has been removed by a business manager. You no longer have access to this business workspace.",
                NotificationType.EMPLOYEE_REMOVED,
                ReferenceType.BUSINESS
        );
        appointmentRepository.unassignGroomerFromAppointments(targetMembership.getId());
        // Remove business membership, not the actual user account
        businessMembersRepository.delete(targetMembership);
        return new DeleteUserResponse(
                "Successfully removed user from business."
        );
    }

    public ChangeAppearanceResponse changeAppearance(ChangeAppearanceRequest request) {
        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
        UserDashboard user = userDashboardRepository.findById(groomerId).orElseThrow();
        user.setThemePreference(request.getThemePreference());
        userDashboardRepository.save(user);
        return new ChangeAppearanceResponse("Successfully changed theme.");
    }
}
