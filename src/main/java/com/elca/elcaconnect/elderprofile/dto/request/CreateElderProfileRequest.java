package com.elca.elcaconnect.elderprofile.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import static com.elca.elcaconnect.elderprofile.error.ElderValidationCode.RELATIONSHIP_TYPE_TOO_LONG;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateElderProfileRequest extends ElderProfileDetailsRequest {
    @Size(max = 50, message = RELATIONSHIP_TYPE_TOO_LONG)
    String creatorRelationshipType;
}
