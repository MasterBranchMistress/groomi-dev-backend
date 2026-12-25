
package org.groomi.groomidevbackend.database.business.repository;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "business_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_business_members_group_user",
                        columnNames = {"business_group_id", "user_id"}
                )
        }
)
public class BusinessMembers {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name="email")
    private String email;

    @Column(name = "business_group_id", nullable = false)
    private UUID businessGroupId;

    @Column(name = "business_id", nullable = false)
    private UUID businessId;

    @Column(name = "user_id")
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false, length = 20)
    private UserType userType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}
