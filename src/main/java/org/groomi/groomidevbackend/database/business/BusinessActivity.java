
package org.groomi.groomidevbackend.database.business;

import jakarta.persistence.Table;
import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BusinessActivity {
    private UUID id;
    private UUID businessId;
    private UUID groomerId;
    private String title;
    private String description;
    private String time;
}
