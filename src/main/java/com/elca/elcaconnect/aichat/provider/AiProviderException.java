package com.elca.elcaconnect.aichat.provider;

import com.elca.elcaconnect.aichat.error.AiChatErrorCode;
import lombok.Getter;

@Getter
public class AiProviderException extends RuntimeException {
    private final AiChatErrorCode errorCode;

    public AiProviderException(AiChatErrorCode errorCode) {
        super(errorCode.defaultMessage());
        this.errorCode = errorCode;
    }

    public AiProviderException(AiChatErrorCode errorCode, Throwable cause) {
        super(errorCode.defaultMessage(), cause);
        this.errorCode = errorCode;
    }
}
