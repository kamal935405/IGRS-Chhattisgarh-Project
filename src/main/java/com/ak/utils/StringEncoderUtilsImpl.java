package com.ak.utils;

import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Objects;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component
public class StringEncoderUtilsImpl implements StringEncoderUtils {
	private static String algorithm = "AES/CBC/PKCS5Padding";

	@Override
	public String encodeString(@NonNull String raw, SecretKey key) {

		Objects.requireNonNull(raw, "Raw String is null");

		if (raw.isEmpty())
			Objects.requireNonNull(null, "Raw String is Empty");

		try {
			return doEncode(raw, key);
		} catch (InvalidKeyException | NoSuchAlgorithmException | NoSuchPaddingException
				| InvalidAlgorithmParameterException | BadPaddingException | IllegalBlockSizeException e) {
			e.printStackTrace();
		}
		return raw;

	}

	@Override
	public String decodeString(@NonNull String decodeRaw, SecretKey key) {
		Objects.requireNonNull(decodeRaw, "Decode-Raw String is null");
		
		try {
			
			Integer.valueOf(decodeRaw);
			return decodeRaw;
		} catch (NumberFormatException e) {
			return doDecode(decodeRaw, key);
		}
		
	}

	private String doEncode(String src, SecretKey key) throws NoSuchAlgorithmException, InvalidKeyException,
			NoSuchPaddingException, InvalidAlgorithmParameterException, BadPaddingException, IllegalBlockSizeException {

		return encrypt(src, key);
	}

	private String doDecode(String src, SecretKey key) {

		String plainText = null;
		try {
			plainText = decrypt(src, key);
		} catch (InvalidKeyException e) {
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InvalidAlgorithmParameterException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (BadPaddingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalBlockSizeException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return plainText;
	}

	@Override
	public SecretKey generateKey() {
		try {
			KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
			keyGenerator.init(128);

			return keyGenerator.generateKey();
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}

	/*
	 * private SecretKey getKeyFromPassword(String password, String salt) throws
	 * NoSuchAlgorithmException, InvalidKeySpecException {
	 * 
	 * SecretKeyFactory factory =
	 * SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256"); KeySpec spec = new
	 * PBEKeySpec(password.toCharArray(), salt.getBytes(), 65536, 256); SecretKey
	 * secret = new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
	 * return secret; }
	 */

	@Override
	public IvParameterSpec generateIv() {
		byte[] iv = new byte[16];

		/* new SecureRandom().nextBytes(iv); */

		return new IvParameterSpec(iv);
	}

	private String encrypt(String input, SecretKey key) throws NoSuchPaddingException, NoSuchAlgorithmException,
			InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {

		Cipher cipher = Cipher.getInstance(algorithm);
		cipher.init(Cipher.ENCRYPT_MODE, key, generateIv());
		byte[] cipherText = cipher.doFinal(input.getBytes());
		return Base64.getEncoder().encodeToString(cipherText);
	}

	private String decrypt(String cipherText, SecretKey key) throws NoSuchPaddingException, NoSuchAlgorithmException,
			InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {

		Cipher cipher = Cipher.getInstance(algorithm);
		cipher.init(Cipher.DECRYPT_MODE, key, generateIv());
		byte[] plainText = cipher.doFinal(Base64.getDecoder().decode(cipherText));
		return new String(plainText);
	}
}
