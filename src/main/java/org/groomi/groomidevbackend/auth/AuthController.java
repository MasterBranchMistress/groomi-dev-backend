package org.groomi.groomidevbackend.auth;

import jakarta.validation.Valid;
import org.groomi.groomidevbackend.auth.dto.change_password.ChangePasswordRequest;
import org.groomi.groomidevbackend.auth.dto.change_password.ChangePasswordResponse;
import org.groomi.groomidevbackend.auth.dto.change_password.LoggedInPasswordChangeRequest;
import org.groomi.groomidevbackend.auth.dto.change_password.LoggedInPasswordChangeResponse;
import org.groomi.groomidevbackend.auth.dto.delete.DeleteAccountRequest;
import org.groomi.groomidevbackend.auth.dto.delete.DeleteAccountResponse;
import org.groomi.groomidevbackend.auth.dto.forgot_password.*;
import org.groomi.groomidevbackend.auth.dto.login.LoginRequest;
import org.groomi.groomidevbackend.auth.dto.login.LoginResponse;
import org.groomi.groomidevbackend.auth.dto.logout.LogoutRequest;
import org.groomi.groomidevbackend.auth.dto.logout.LogoutResponse;
import org.groomi.groomidevbackend.auth.dto.register.RegisterRequest;
import org.groomi.groomidevbackend.auth.dto.register.RegisterResponse;
import org.groomi.groomidevbackend.auth.email_service.EmailService;
import org.groomi.groomidevbackend.shared_packages.api_response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final EmailService emailService;

    public AuthController(AuthService authService, EmailService emailService) {
        this.authService = authService;
        this.emailService = emailService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>("User registered successfully",
                        authService.register(request, emailService)
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>("Login Successful", authService.login(request)))
                ;
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<LogoutResponse>> logout(
            @Valid @RequestBody LogoutRequest request
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>("Logout Successful", authService.logout(request)))
                ;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<SendVerificationLinkResponse>> sendVerificationLinkToUsersEmail(
            @Valid @RequestBody SendVerificationLinkToUsersEmail request
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>("Email successfully sent.", authService.sendVerificationLinkToUsersEmail(request, emailService)));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<ChangePasswordResponse>> resetUserPassword(
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>("password changed successfully", authService.changePassword(request)));
    }
    @PostMapping("/change-password-logged-in")
    public ResponseEntity<ApiResponse<LoggedInPasswordChangeResponse>> changePasswordWhileLoggedIn(
            @Valid @RequestBody LoggedInPasswordChangeRequest request
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>("password changed successfully", authService.changePasswordWhileLoggedIn(request)));
    }



    @PostMapping("/delete-account")
    public ResponseEntity<ApiResponse<DeleteAccountResponse>> deleteAccount(
            @Valid @RequestBody DeleteAccountRequest request
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>("account deleted successfully", authService.deleteAccount(request)));
    }

    @GetMapping("/verify-new-account")
    public ResponseEntity<String> verifyNewAccount(
            @RequestParam String token
    ) {
        String html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Open Groomi</title>
                    <script>
                         window.location.href = "groomr://verify-new-account?token=%s";
                      </script>
                </head>
                <body>
                    <h2>Opening Groomi...</h2>
                    <p>If the app doesn't open, tap below.</p>
                    <a href="groomr://verify-new-account?token=%s">
                        Open Groomi
                    </a>
                </body>
                </html>
                """.formatted(token, token);
        authService.verifyAccount(token);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }

    @GetMapping("/verify-reset-password-token")
    public ResponseEntity<String> verifyResetPasswordToken(
            @RequestParam String token
    ) {
        String html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Open Groomi</title>
                    <script>
                         window.location.href = "groomr://reset-password?token=%s";
                      </script>
                </head>
                <body>
                    <h2>Opening Groomi...</h2>
                    <p>If the app doesn't open, tap below.</p>
                    <a href="groomr://reset-password?token=%s">
                        Open Groomi
                    </a>
                </body>
                </html>
                """.formatted(token, token);

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }
}