package org.groomi.groomidevbackend.auth.dto.register;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.groomi.groomidevbackend.database.business.repository.UserType;

@Data

public class RegisterRequest {
    @NonNull
    private String firstName;

    @NonNull
    private String lastName;
    private String photoUrl;
    @Pattern(
            regexp = "^\\+?[0-9\\s\\-()]{10,20}$",
            message = "Invalid Phone Number."
    )
    private String phoneNumber;

    @Email(message = "Invalid Email Address.")
    private String email;

    @Size(min = 6)
    private String password;
}
