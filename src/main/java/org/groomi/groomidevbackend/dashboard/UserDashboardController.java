package org.groomi.groomidevbackend.dashboard;

import jakarta.validation.Valid;

import org.groomi.groomidevbackend.dashboard.dto.appearance.ChangeAppearanceRequest;
import org.groomi.groomidevbackend.dashboard.dto.appearance.ChangeAppearanceResponse;
import org.groomi.groomidevbackend.dashboard.dto.create.CreateUserRequest;
import org.groomi.groomidevbackend.dashboard.dto.create.CreateUserResponse;
import org.groomi.groomidevbackend.dashboard.dto.delete.DeleteUserRequest;
import org.groomi.groomidevbackend.dashboard.dto.delete.DeleteUserResponse;
import org.groomi.groomidevbackend.dashboard.dto.load_user_dashboard.LoadUserDashboardRequest;
import org.groomi.groomidevbackend.dashboard.dto.read.ReadUserRequest;
import org.groomi.groomidevbackend.dashboard.dto.read.ReadUserResponse;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateEmployeeRequest;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateEmployeeResponse;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateUserRequest;
import org.groomi.groomidevbackend.dashboard.dto.update.UpdateUserResponse;
import org.groomi.groomidevbackend.shared_packages.api_response.ApiResponse;
import org.groomi.groomidevbackend.dashboard.dto.load_user_dashboard.LoadUserDashboardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserDashboardController {

    private final UserDashboardService UserDashboardService;

    public UserDashboardController(UserDashboardService UserDashboardService) {
        this.UserDashboardService = UserDashboardService;
    }

    @PostMapping("/dashboard")
    public ResponseEntity<ApiResponse<LoadUserDashboardResponse>> loadUserDashboard(
    @Valid @RequestBody
    LoadUserDashboardRequest request
    ) {
        LoadUserDashboardResponse user =  UserDashboardService.loadUserDashboard(request.getToken());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Dashboard Info Loaded Successfully",
                        user
                ));
    }

    @PostMapping("/read-user")
    public ResponseEntity<ApiResponse<ReadUserResponse>> loadUserDashboard(
            @Valid @RequestBody
            ReadUserRequest request
    ) {
        ReadUserResponse user = UserDashboardService.readUser(request.getUserId(), request.getGroomerToken());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "User Loaded Successfully",
                        user
                ));
    }
    @PostMapping("/update-user")
    public ResponseEntity<ApiResponse<UpdateUserResponse>> updateUser(
            @Valid @RequestBody
            UpdateUserRequest request
    ) {
        UpdateUserResponse user = UserDashboardService.updateUser(request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "User Updated Successfully",
                        user
                ));
    }
    @PostMapping("/update-employee")
    public ResponseEntity<ApiResponse<UpdateEmployeeResponse>> updateUser(
            @Valid @RequestBody
            UpdateEmployeeRequest request
    ) {
        UpdateEmployeeResponse employee = UserDashboardService.updateEmployee(request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "employee Updated Successfully",
                        employee
                ));
    }



    @PostMapping("/create-user")
    public ResponseEntity<ApiResponse<CreateUserResponse>> createUser(
            @Valid @RequestBody
            CreateUserRequest request
    ) {
        CreateUserResponse user = UserDashboardService.createUser(request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "User Created Successfully",
                        user
                ));
    }

    @PostMapping("/delete-user")
    public ResponseEntity<ApiResponse<DeleteUserResponse>> deleteUser(
            @Valid @RequestBody
            DeleteUserRequest request
    ) {
        DeleteUserResponse user = UserDashboardService.deleteUser(request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "User deleted Successfully",
                        user
                ));
    }

    @PostMapping("/update-appearance")
    public ResponseEntity<ApiResponse<ChangeAppearanceResponse>> updateAppTheme(
            @Valid @RequestBody
            ChangeAppearanceRequest request
    ) {
        ChangeAppearanceResponse response = UserDashboardService.changeAppearance(request);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Theme Updated Successfully",
                        response
                ));
    }

}
