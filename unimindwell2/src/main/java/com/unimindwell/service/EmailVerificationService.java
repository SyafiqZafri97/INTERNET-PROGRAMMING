package com.unimindwell.service;

import com.unimindwell.entity.EmailVerification;

public interface EmailVerificationService {

    void generateOtp(Long userId);

    boolean verifyOtp(Long userId, String otpCode);

}