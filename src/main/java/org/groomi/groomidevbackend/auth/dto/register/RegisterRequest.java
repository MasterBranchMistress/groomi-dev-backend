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
@NotBlank
public class RegisterRequest {
    private String firstName;
    private String lastName;
    private String photoUrl;
    private UserType userType;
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
