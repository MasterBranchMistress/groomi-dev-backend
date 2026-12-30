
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
    private final JwtService jwtService;

    public UserDashboardService(
            UserDashboardRepository userDashboardRepository,
            BusinessMembersRepository businessMembersRepository,
            BusinessesRepository businessesRepository,
            BusinessGroupsRepository businessGroupsRepository, AppointmentRepository appointmentRepository, EmailService emailService, PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userDashboardRepository = userDashboardRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.businessesRepository = businessesRepository;
        this.businessGroupsRepository = businessGroupsRepository;
        this.appointmentRepository = appointmentRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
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

        System.out.println("========== UPDATE EMPLOYEE START ==========");

        System.out.println("Employee ID received: {}" + request.getEmployeeId());
        System.out.println("Business ID received: {}" + request.getBusinessId());
        System.out.println("User type requested: {}" + request.getUserType());
        System.out.println("Email received: {}" + request.getEmail());

        // Extract groomer ID
        System.out.println("STEP 1: Extracting groomer ID from token");

        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());

        System.out.println("STEP 1 COMPLETE: Groomer ID = {}" + groomerId);

        // Find groomer membership
        System.out.println("STEP 2: Looking up groomer membership");

        var groomerMembership = businessMembersRepository
                .findByUserId(groomerId)
                .orElseThrow(() -> {
                    System.out.println("GROOMER MEMBERSHIP NOT FOUND. User ID: {}" + groomerId);
                    return new RuntimeException("Groomer membership not found.");
                });

        System.out.println("STEP 2 COMPLETE: Groomer membership found");
        System.out.println("Groomer membership ID: {}" + groomerMembership.getId());
        System.out.println("Groomer business group: {}" + groomerMembership.getBusinessGroupId());
        System.out.println("Groomer business ID: {}" + groomerMembership.getBusinessId());
        System.out.println("Groomer user type: {}" + groomerMembership.getUserType());

        // Find employee account
        System.out.println("STEP 3: Looking up employee account");

        var employeeData = userDashboardRepository
                .findById(request.getEmployeeId())
                .orElseThrow(() -> {
                    System.out.println("EMPLOYEE ACCOUNT NOT FOUND. Employee ID: {}" + request.getEmployeeId());
                    return new AccountDoesNotExistException();
                });

        System.out.println("STEP 3 COMPLETE: Employee account found");
        System.out.println("Employee ID: {}" + employeeData.getId());
        System.out.println("Employee email: {}" + employeeData.getEmail());

        // Find employee membership
        System.out.println("STEP 4: Looking up employee membership");

        var userMembership = businessMembersRepository
                .findByUserId(employeeData.getId())
                .orElseThrow(() -> {
                    System.out.println("EMPLOYEE MEMBERSHIP NOT FOUND. User ID: {}" + employeeData.getId());
                    return new RuntimeException("Employee membership not found.");
                });

        System.out.println("STEP 4 COMPLETE: Employee membership found");
        System.out.println("Employee membership ID: {}" + userMembership.getId());
        System.out.println("Employee business group: {}" + userMembership.getBusinessGroupId());
        System.out.println("Employee business ID: {}" + userMembership.getBusinessId());
        System.out.println("Employee user type: {}" + userMembership.getUserType());

        // Verify both users belong to the same business group
        System.out.println("STEP 5: Checking business group authorization");

        if (!Objects.equals(
                userMembership.getBusinessGroupId(),
                groomerMembership.getBusinessGroupId()
        )) {
            System.out.println("AUTHORIZATION FAILED: Business group mismatch");
            System.out.println("Groomer group: {}" + groomerMembership.getBusinessGroupId());
            System.out.println("Employee group: {}" + userMembership.getBusinessGroupId());

            throw new RuntimeException("User is not allowed to update this user.");
        }

        System.out.println("STEP 5 COMPLETE: Business group authorization passed");

        // Employees cannot update users
        System.out.println("STEP 6: Checking groomer permissions");

        if (groomerMembership.getUserType() == UserType.EMPLOYEE) {
            System.out.println("AUTHORIZATION FAILED: Employee attempted to update another user.");
            throw new RuntimeException("User cannot update employees at this time.");
        }

        // Managers cannot update owners or other managers
        if (groomerMembership.getUserType() == UserType.MANAGER
                && userMembership.getUserType() != UserType.EMPLOYEE) {

            System.out.println("AUTHORIZATION FAILED: Manager attempted to update non-employee.");
            System.out.println("Target user type: {}" + userMembership.getUserType());

            throw new RuntimeException("Manager cannot update this employee.");
        }

        System.out.println("STEP 6 COMPLETE: Groomer permissions passed");

        // Check whether email changed BEFORE updating it
        System.out.println("STEP 7: Checking email changes");

        boolean emailChanged = !employeeData.getEmail()
                .equalsIgnoreCase(request.getEmail());

        System.out.println("Email changed: {}" + emailChanged);

        // Update user information
        System.out.println("STEP 8: Updating employee account fields");

        employeeData.setFirstName(request.getFirstName());
        employeeData.setLastName(request.getLastName());
        employeeData.setEmail(request.getEmail());
        employeeData.setPhoneNumber(request.getPhoneNumber());

        System.out.println("STEP 8 COMPLETE: Employee account fields updated");

        // Update membership
        System.out.println("STEP 9: Updating employee membership");

        userMembership.setBusinessGroupId(groomerMembership.getBusinessGroupId());
        userMembership.setBusinessId(request.getBusinessId());
        userMembership.setUserType(request.getUserType());
        userMembership.setUserId(employeeData.getId());
        userMembership.setEmail(request.getEmail());
        userMembership.setUpdatedAt(OffsetDateTime.now());

        System.out.println("STEP 9 COMPLETE: Membership fields updated");
        System.out.println("New business ID: {}" + userMembership.getBusinessId());
        System.out.println("New user type: {}" + userMembership.getUserType());

        // Handle email changes
        if (emailChanged) {

            System.out.println("STEP 10: Email changed. Starting verification process");

            employeeData.setEmailVerified(false);

            String token = jwtService.generateToken(
                    employeeData,
                    TokenType.VERIFY_ACCOUNT
            );

            System.out.println("STEP 10 COMPLETE: Verification token generated");

            assert token != null;

            System.out.println("STEP 11: Sending verification email to {}" + employeeData.getEmail());

            emailService.sendRegisterNewAccountEmail(
                    "masterbranchmistress@gmail.com", //TODO: AWS sucks.
                    employeeData.getFirstName(),
                    "http://localhost:8080/auth/verify-new-account?token=" + token
            );

            System.out.println("STEP 11 COMPLETE: Verification email sent");
        } else {
            System.out.println("STEP 10 SKIPPED: Email has not changed");
        }

        // Save employee account
        System.out.println("STEP 12: Saving employee account");

        userDashboardRepository.save(employeeData);

        System.out.println("STEP 12 COMPLETE: Employee account saved");

        // Save membership
        System.out.println("STEP 13: Saving employee membership");

        businessMembersRepository.save(userMembership);

        System.out.println("STEP 13 COMPLETE: Employee membership saved");

        System.out.println("========== UPDATE EMPLOYEE SUCCESS ==========");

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

        if(!groomerMembership.getBusinessGroupId().equals(targetMembership.getBusinessGroupId())){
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
        appointmentRepository.unassignGroomerFromAppointments( targetMembership.getId() );
        // Remove business membership, not the actual user account
        businessMembersRepository.delete(targetMembership);
        return new DeleteUserResponse(
                "Successfully removed user from business."
        );
    }
    public ChangeAppearanceResponse changeAppearance(ChangeAppearanceRequest request) {
        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
        UserDashboard user =  userDashboardRepository.findById(groomerId).orElseThrow();
        user.setThemePreference(request.getThemePreference());
        userDashboardRepository.save(user);
        return new ChangeAppearanceResponse("Successfully changed theme.");
    }
}
