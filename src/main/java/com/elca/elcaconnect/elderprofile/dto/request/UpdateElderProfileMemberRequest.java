package com.elca.elcaconnect.elderprofile.dto.request;

import com.elca.elcaconnect.elderprofile.enums.ElderMemberRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import static com.elca.elcaconnect.elderprofile.error.ElderValidationCode.*;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateElderProfileMemberRequest {
    @NotNull(message = MEMBER_ROLE_REQUIRED)
    ElderMemberRole memberRole;

    @Size(max = 50, message = RELATIONSHIP_TYPE_TOO_LONG)
    String relationshipType;

    @NotNull(message = VERSION_REQUIRED)
    @PositiveOrZero(message = VERSION_INVALID)
    Long version;
}
