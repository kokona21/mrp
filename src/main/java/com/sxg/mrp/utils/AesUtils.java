package com.sxg.mrp.utils;

import com.sxg.common.exception.CommonException;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 暂不使用
 * @author: jisai
 * @date: 2025/5/19 15:53
 */
@Slf4j
public final class AesUtils {

    private AesUtils() {}

    public static SecretKey generateKey() throws NoSuchAlgorithmException {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(128);
        return generator.generateKey();
    }

    public static byte[] generateIV() {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    public static String encrypt(String plainText, SecretKey key) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        byte[] iv = generateIV();
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        //    拼接 iv + 密文
        byte[] combined = new byte[iv.length + cipherText.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(cipherText, 0, combined, iv.length, cipherText.length);
        return Base64.getEncoder().encodeToString(combined);
    }

    public static String decrypt(String base64Data, SecretKey key) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        byte[] combined = Base64.getDecoder().decode(base64Data);
        byte[] iv = new byte[16];
        byte[] cipherText = new byte[combined.length - iv.length];
        System.arraycopy(combined, 0, iv, 0, iv.length);
        System.arraycopy(combined, iv.length, cipherText, 0, cipherText.length);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
        byte[] decrypted = cipher.doFinal(cipherText);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    public static String encryptToBase64(String plainText, String key, String iv) {
        try {
            byte[] cipherText = getEncryptBytes(plainText, getKeyFromString(key), iv.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(cipherText);
        } catch (Exception e) {
            log.error("加密失败", e);
            throw new CommonException("加密失败", e);
        }
    }

    public static String decryptFromBase64(String base64Data, String key, String iv) {
        try {
            byte[] cipherText = Base64.getDecoder().decode(base64Data);
            byte[] decrypted = getDecryptBytes(cipherText, getKeyFromString(key), iv.getBytes(StandardCharsets.UTF_8));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("解密失败", e);
            throw new CommonException("解密失败", e);
        }
    }

    public static String encryptToHex(String plainText, String key, String iv) {
        try {
            SecretKey secretKey = getKeyFromString(key);
            byte[] encryptBytes = getEncryptBytes(plainText, secretKey, iv.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encryptBytes) {
                hexString.append(String.format("%02X", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            log.info("加密失败", e);
            throw new CommonException("加密失败", e);
        }
    }

    public static String decryptFromHex(String hexData, String key, String iv) {
        try {
            SecretKey secretKey = getKeyFromString(key);
            byte[] cipherText = new byte[hexData.length() / 2];
            for (int i = 0; i < hexData.length(); i += 2) {
                cipherText[i / 2] = (byte) ((Character.digit(hexData.charAt(i), 16) << 4)
                        + Character.digit(hexData.charAt(i + 1), 16));
            }
            byte[] decryptBytes = getDecryptBytes(cipherText, secretKey, iv.getBytes(StandardCharsets.UTF_8));
            return new String(decryptBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.info("解密失败", e);
            throw new CommonException("解密失败", e);
        }
    }

    /**
     * 将字符串转换为SecretKey
     * @param key 字符串密钥
     * @return SecretKey 对象
     */
    private static SecretKey getKeyFromString(String key) {
        byte[] bytes = key.getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(bytes, "AES");
    }

    private static byte[] getEncryptBytes(String plainText, SecretKey key, byte[] ivBytes) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        IvParameterSpec iv = new IvParameterSpec(ivBytes);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        return cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] getDecryptBytes(byte[] cipherText, SecretKey key, byte[] ivBytes) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(ivBytes));
        return cipher.doFinal(cipherText);
    }
}
