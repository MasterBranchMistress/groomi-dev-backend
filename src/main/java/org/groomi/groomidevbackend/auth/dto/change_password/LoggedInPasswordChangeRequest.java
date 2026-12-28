package org.groomi.groomidevbackend.auth.dto.change_password;

import lombok.Data;

@Data
public class LoggedInPasswordChangeRequest {
    String currentPassword;
    String newPassword;
    String confirmPassword;
    String groomerToken;
}
