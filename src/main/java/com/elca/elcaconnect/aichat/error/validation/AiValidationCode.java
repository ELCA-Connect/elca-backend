package com.elca.elcaconnect.aichat.error.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AiValidationCode {
    public static final String CONVERSATION_TITLE_REQUIRED = "CONVERSATION_TITLE_REQUIRED";

    public static final String CONVERSATION_TITLE_TOO_LONG = "CONVERSATION_TITLE_TOO_LONG";

    public static final String VERSION_REQUIRED = "VERSION_REQUIRED";

    public static final String VERSION_INVALID = "VERSION_INVALID";

    public static final String CLIENT_MESSAGE_ID_REQUIRED = "CLIENT_MESSAGE_ID_REQUIRED";

    public static final String MESSAGE_CONTENT_TOO_LONG = "MESSAGE_CONTENT_TOO_LONG";

    public static final String PAGE_INVALID = "AI_PAGE_INVALID";

    public static final String PAGE_SIZE_INVALID = "AI_PAGE_SIZE_INVALID";

}
