package org.groomi.groomidevbackend.auth;

import jakarta.transaction.Transactional;
import lombok.val;
import org.groomi.groomidevbackend.auth.dto.change_password.ChangePasswordRequest;
import org.groomi.groomidevbackend.auth.dto.change_password.ChangePasswordResponse;
import org.groomi.groomidevbackend.auth.dto.change_password.LoggedInPasswordChangeRequest;
import org.groomi.groomidevbackend.auth.dto.change_password.LoggedInPasswordChangeResponse;
import org.groomi.groomidevbackend.auth.dto.delete.DeleteAccountRequest;
import org.groomi.groomidevbackend.auth.dto.delete.DeleteAccountResponse;
import org.groomi.groomidevbackend.auth.dto.forgot_password.SendVerificationLinkToUsersEmail;
import org.groomi.groomidevbackend.auth.dto.forgot_password.SendVerificationLinkResponse;
import org.groomi.groomidevbackend.auth.dto.login.LoginRequest;
import org.groomi.groomidevbackend.auth.dto.login.LoginResponse;
import org.groomi.groomidevbackend.auth.dto.logout.LogoutRequest;
import org.groomi.groomidevbackend.auth.dto.logout.LogoutResponse;
import org.groomi.groomidevbackend.auth.dto.register.RegisterRequest;
import org.groomi.groomidevbackend.auth.dto.register.RegisterResponse;
import org.groomi.groomidevbackend.auth.dto.verify_account.forgot_password.VerifyAccountResponse;
import org.groomi.groomidevbackend.auth.email_service.EmailService;
import org.groomi.groomidevbackend.auth.exception_handlers.login.InvalidCredentialsException;
import org.groomi.groomidevbackend.auth.exception_handlers.login.UnverifiedAccountException;
import org.groomi.groomidevbackend.auth.exception_handlers.register.AccountAlreadyExistsException;
import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.auth.token_generator.token_types.TokenType;
import org.groomi.groomidevbackend.dashboard.UserDashboard;
import org.groomi.groomidevbackend.dashboard.UserDashboardRepository;
import org.groomi.groomidevbackend.database.appointments.repository.AppointmentRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembers;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembersRepository;
import org.groomi.groomidevbackend.database.business.repository.UserType;
import org.groomi.groomidevbackend.notifications.NotificationService;
import org.groomi.groomidevbackend.notifications.dto.read.ReadNotificationsRequest;
import org.groomi.groomidevbackend.notifications.enums.NotificationType;
import org.groomi.groomidevbackend.notifications.enums.ReferenceType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final UserDashboardRepository userDashboardRepository;
    private final BusinessMembersRepository businessMembersRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;
    private final JwtService jwtService;


    public AuthService(
            UserDashboardRepository userDashboardRepository,
            BusinessMembersRepository businessMembersRepository,
            AppointmentRepository appointmentRepository,
            PasswordEncoder passwordEncoder, NotificationService notificationService,
            JwtService jwtService
    ) {
        this.userDashboardRepository = userDashboardRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.appointmentRepository = appointmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
        this.jwtService = jwtService;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request, EmailService emailService) {
        if (userDashboardRepository.existsByEmail(request.getEmail())) {
            throw new AccountAlreadyExistsException(request.getEmail());
        }
        UserDashboard user = new UserDashboard(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getPhotoUrl()

        );
        user.setPhotoUrl(request.getPhotoUrl());
        user.setEmailVerified(false);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setCreatedAt(Instant.now());
        UserDashboard savedUser = userDashboardRepository.save(user);
        String token = jwtService.generateToken(savedUser, TokenType.VERIFY_ACCOUNT);
        assert token != null;

        emailService.sendRegisterNewAccountEmail(
//                savedUser.getEmail(),
                "masterbranchmistress@gmail.com",
                savedUser.getFirstName(),
                "http://localhost:8080/auth/verify-new-account?token="
                        + token);


        return new RegisterResponse(
                savedUser.getId(),
                request.getEmail()
        );
    }

    public LoginResponse login(LoginRequest request) {
        UserDashboard user = userDashboardRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new InvalidCredentialsException(request.getEmail(), request.getPassword())
                );
        boolean valid = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());
        boolean verified = user.getEmailVerified().equals(true);
        if (!valid) {
            throw new InvalidCredentialsException(request.getEmail(), request.getPassword());
        }
        if (!verified) {
            throw new UnverifiedAccountException(user.getEmailVerified());
        }
        String token = jwtService.generateToken(user, TokenType.SESSION_LOGGED_IN);

        return new LoginResponse(
                user.getId(),
                user.getEmail(),
                token

        );
    }

    public SendVerificationLinkResponse sendVerificationLinkToUsersEmail(SendVerificationLinkToUsersEmail request, EmailService emailService) {
        UserDashboard user = userDashboardRepository.findByEmail(request.getEmail()).orElseThrow();
        String token = jwtService.generateToken(user, TokenType.PASSWORD_RESET);
        try {

            assert token != null;
            emailService.sendPasswordResetEmail(
                    user.getEmail(),
                    user.getFirstName(),
                    "http://localhost:8080/auth/verify-reset-password-token?token=" + token
            );
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        //TODO: remove token from this
        return new SendVerificationLinkResponse("Password reset email sent: " + token);
    }

    public LogoutResponse logout(LogoutRequest request) {
        //TODO: invalidate token
        return new LogoutResponse("User Logged out");
    }

    public void verifyAccount(String token) {
        if (!jwtService.isTokenType(token, TokenType.VERIFY_ACCOUNT)) {
            throw new IllegalArgumentException("Invalid password reset token");
        }
        UUID userId = jwtService.extractUserId(token);
        UserDashboard user = userDashboardRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );
        user.setEmailVerified(true);
        userDashboardRepository.save(user);
        new VerifyAccountResponse("Account verified successfully.", user.getEmailVerified());
    }

    public ChangePasswordResponse changePassword(ChangePasswordRequest request) {
        var token = request.getToken();
        if (!jwtService.isTokenType(token, TokenType.PASSWORD_RESET)) {
            return new ChangePasswordResponse("Unable to reset password. Wrong Token Type.");
        }
        UUID userId = jwtService.extractUserId(token);
        UserDashboard user = userDashboardRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        var newPassword = request.getNewPassword();

        var encodedPassword = passwordEncoder.encode(newPassword);

        user.setPasswordHash(encodedPassword);

        userDashboardRepository.save(user);
        return new ChangePasswordResponse("Password changed successfully");

    }

    @Transactional
    public DeleteAccountResponse deleteAccount(DeleteAccountRequest request) {
        var token = request.getGroomerToken();
        if (!jwtService.isTokenType(token, TokenType.SESSION_LOGGED_IN)) {
            throw new RuntimeException("User is not logged in.");
        }
        UUID userId = jwtService.extractUserId(token);
        UserDashboard user = userDashboardRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (!user.getId().equals(request.getGroomerId())) {
            throw new RuntimeException(
                    "User is unauthorized to delete this account."
            );
        }
        var memberships = businessMembersRepository.findAllByUserId(userId);
        boolean ownsBusinesses = memberships.stream()
                .anyMatch(membership -> membership.getUserType() == UserType.OWNER);

        if (ownsBusinesses) {
            throw new IllegalStateException(
                    "Transfer business ownership before deleting your account."
            );
        }

        // Unassign appointments for each business membership.
        for (var membership : memberships) {
            appointmentRepository.unassignGroomerFromAppointments(
                    membership.getUserId()
            );
        }
        businessMembersRepository.deleteAll(memberships);
        userDashboardRepository.delete(user);

        return new DeleteAccountResponse("Account deleted successfully.");
    }

    @Transactional
    public LoggedInPasswordChangeResponse changePasswordWhileLoggedIn(
            LoggedInPasswordChangeRequest request
    ) {
        var token = request.getGroomerToken();

        if (!jwtService.isTokenType(token, TokenType.SESSION_LOGGED_IN)) {
            throw new RuntimeException("User is not logged in.");
        }

        UUID userId = jwtService.extractUserId(token);

        UserDashboard user = userDashboardRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        String currentPassHash = user.getPasswordHash();

        if (currentPassHash == null ||
                !passwordEncoder.matches(request.getCurrentPassword(), currentPassHash)) {
            throw new RuntimeException("Current password does not match.");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("New password does not match.");
        }

        if (passwordEncoder.matches(request.getNewPassword(), currentPassHash)) {
            throw new RuntimeException("New password must be different from current password.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));

        userDashboardRepository.save(user);

        return new LoggedInPasswordChangeResponse(
                "Password changed successfully."
        );
    }
}