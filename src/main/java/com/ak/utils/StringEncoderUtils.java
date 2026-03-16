package com.ak.utils;

import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

@Service
public interface StringEncoderUtils {

	String encodeString(@NonNull String raw, SecretKey key);

	String decodeString(@NonNull String decodeRaw, SecretKey key);

	SecretKey generateKey();

	IvParameterSpec generateIv();
}
