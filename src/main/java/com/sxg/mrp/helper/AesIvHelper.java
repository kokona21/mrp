package com.sxg.mrp.helper;

import com.sxg.common.exception.CommonException;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

/**
 * @author: jisai
 * @date: 2025/5/20 8:51
 */
@Slf4j
public record AesIvHelper(String pwd, String iv) {

    /**
     * 将传入的明文转换为密文
     *
     * @param str 明文
     * @return 密文
     */
    public String encode(String str) {
        byte[] result;
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
            random.setSeed(pwd.getBytes());
            keyGenerator.init(128, random);
            SecretKey secretKey = keyGenerator.generateKey();
            byte[] encodedFormat = secretKey.getEncoded();
            SecretKeySpec key = new SecretKeySpec(encodedFormat, "AES");
            //    向量
            IvParameterSpec ivParam = new IvParameterSpec(iv.getBytes());
            //    创建密码器
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key, ivParam);
            byte[] byteContent = str.getBytes();
            result = cipher.doFinal(byteContent);
        } catch (Exception e) {
            log.error("加密失败", e);
            throw new CommonException("加密失败:" + e.getMessage(), e);
        }
        return this.parseByte2HexStr(result);
    }

    /**
     * 将传入的密文转换为明文
     *
     * @param str 密文
     * @return 明文
     */
    public String decode(String str) {
        byte[] result;
        byte[] content = this.parseHex2Byte(str);
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
            random.setSeed(pwd.getBytes());
            keyGenerator.init(128, random);
            SecretKey secretKey = keyGenerator.generateKey();
            byte[] encodedFormat = secretKey.getEncoded();
            SecretKeySpec key = new SecretKeySpec(encodedFormat, "AES");
            //    向量
            IvParameterSpec ivParam = new IvParameterSpec(iv.getBytes());
            //    创建密码器
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key, ivParam);
            result = cipher.doFinal(content);
        } catch (Exception e) {
            log.error("解密失败", e);
            throw new CommonException("解密失败:" + e.getMessage(), e);
        }
        return new String(result);
    }

    private String parseByte2HexStr(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xFF);
            if (hex.length() == 1) {
                builder.append("0");
            }
            builder.append(hex.toUpperCase());
        }
        return builder.toString();
    }

    private byte[] parseHex2Byte(String hex) {
        byte[] result = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length() / 2; i++) {
            int high = Integer.parseInt(hex.substring(i * 2, i * 2 + 1), 16);
            int low = Integer.parseInt(hex.substring(i * 2 + 1, i * 2 + 2), 16);
            result[i] = (byte) (high * 16 + low);
        }
        return result;
    }
}
