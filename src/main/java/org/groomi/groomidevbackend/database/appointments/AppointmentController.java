package org.groomi.groomidevbackend.database.appointments;

import jakarta.validation.Valid;
import org.groomi.groomidevbackend.database.appointments.dto.read.ReadAppointmentRequest;
import org.groomi.groomidevbackend.database.appointments.dto.read.ReadAppointmentResponse;
import org.groomi.groomidevbackend.shared_packages.api_response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/apppointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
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
}


