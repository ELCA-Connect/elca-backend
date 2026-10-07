package com.elca.elcaconnect.elderprofile.dto.request;

import com.elca.elcaconnect.elderprofile.enums.ElderMemberRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class AddElderProfileMemberRequest {
    @NotBlank(message = MEMBER_EMAIL_REQUIRED)
    @Email(message = MEMBER_EMAIL_INVALID)
    @Size(max = 320, message = MEMBER_EMAIL_TOO_LONG)
    String email;

    @NotNull(message = MEMBER_ROLE_REQUIRED)
    ElderMemberRole memberRole;

    @Size(max = 50, message = RELATIONSHIP_TYPE_TOO_LONG)
    String relationshipType;
}
