package com.unimindwell.dao;

import com.unimindwell.entity.EmailVerification;

public interface EmailVerificationDAO {

    void save(EmailVerification emailVerification);

    EmailVerification findByUserId(Long userId);

    void update(EmailVerification emailVerification);

}