package org.groomi.groomidevbackend.database.appointments;

import jakarta.validation.Valid;
import org.groomi.groomidevbackend.database.appointments.dto.create.CreateAppointmentRequest;
import org.groomi.groomidevbackend.database.appointments.dto.create.CreateAppointmentResponse;
import org.groomi.groomidevbackend.database.appointments.dto.delete.DeleteAppointmentRequest;
import org.groomi.groomidevbackend.database.appointments.dto.delete.DeleteAppointmentResponse;
import org.groomi.groomidevbackend.database.appointments.dto.read.*;
import org.groomi.groomidevbackend.database.appointments.dto.update.UpdateAppointmentRequest;
import org.groomi.groomidevbackend.database.appointments.dto.update.UpdateAppointmentResponse;
import org.groomi.groomidevbackend.shared_packages.api_response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }
    @PostMapping("/read-all-appointments")
    public ResponseEntity<ApiResponse<ReadAllAppointmentsResponse>> readAllAppointments(
            @Valid @RequestBody
            ReadAllAppointmentsRequest request
    ){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved all appointments",
                        appointmentService.readAllAppointments(request)
                ));
    }

    @PostMapping("/read-appointment")
    public ResponseEntity<ApiResponse<ReadAppointmentResponse>> readAppointment(
    @Valid @RequestBody
    ReadAppointmentRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Retrieved Appointment Successfully.",
                        appointmentService.readAppointment(request)
                ));
    }

    @PostMapping("/create-appointment")
    public ResponseEntity<ApiResponse<CreateAppointmentResponse>> createAppointment(
            @Valid @RequestBody CreateAppointmentRequest request
    ) {
        try {
            var response = appointmentService.createAppointment(request);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ApiResponse<>(
                            "Created Appointment Successfully.",
                            response
                    ));

        } catch (Exception error) {
            error.printStackTrace();
            throw error;
        }
    }

    @PostMapping("/delete-appointment")
    public ResponseEntity<ApiResponse<DeleteAppointmentResponse>> createAppointment(
            @Valid @RequestBody
            DeleteAppointmentRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Deleted Appointment Successfully.",
                        appointmentService.deleteAppointment(request)
                ));
    }
    @PostMapping("/update-appointment")
    public ResponseEntity<ApiResponse<UpdateAppointmentResponse>> updateAppointment(
            @Valid @RequestBody
            UpdateAppointmentRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "Updated Appointment Successfully.",
                        appointmentService.updateAppointment(request)
                ));
    }

    @PostMapping("/read-employee-schedule")
    public ResponseEntity<ApiResponse<ReadEmployeeAppointmentsResponse>> updateAppointment(
            @Valid @RequestBody
            ReadEmployeeAppointmentsRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>(
                        "read schedule successfully.",
                        appointmentService.readEmployeeAppointments(request)
                ));
    }


}


