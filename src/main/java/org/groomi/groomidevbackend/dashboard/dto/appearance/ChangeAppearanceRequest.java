package org.groomi.groomidevbackend.dashboard.dto.appearance;

import lombok.Data;
import org.groomi.groomidevbackend.dashboard.enums.ThemePreference;

@Data
public class ChangeAppearanceRequest {
    ThemePreference themePreference;
    String groomerToken;
}
