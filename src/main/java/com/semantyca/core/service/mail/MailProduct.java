package com.semantyca.core.service.mail;

import lombok.Getter;

@Getter
public enum MailProduct {
    mixpla("Mixpla", "otp-mixpla"),
    plastiq("Plastiq", "otp-plastiq");

    private final String displayName;
    private final String otpTemplate;

    MailProduct(String displayName, String otpTemplate) {
        this.displayName = displayName;
        this.otpTemplate = otpTemplate;
    }
}
