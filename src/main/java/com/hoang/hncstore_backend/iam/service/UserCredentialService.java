package com.hoang.hncstore_backend.iam.service;

import com.hoang.hncstore_backend.iam.repository.UserCredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserCredentialService {
    private final UserCredentialRepository userCredentialRepository;


}
