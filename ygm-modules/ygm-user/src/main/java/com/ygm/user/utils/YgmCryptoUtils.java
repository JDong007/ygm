package com.ygm.user.utils;

import cn.hutool.core.util.StrUtil;
import org.dromara.common.encrypt.utils.EncryptUtils;

/**
 * 敏感字段加解密（与 data-model 一致：{@code ygm_user_address.door_pwd}、未来 {@code ygm_user_auth.id_card} 等）。
 * <p>依赖 {@code ygm.sensitive.aes-key}（16/24/32 字节字符串）；未配置时由调用方选择跳过加解密。</p>
 */
public final class YgmCryptoUtils {

    /** 密文前缀，避免对已是密文的字段二次加密 */
    public static final String CIPHER_PREFIX = "YGM$AES$";

    private YgmCryptoUtils() {
    }

    /**
     * 将原始密钥裁剪或右侧补 {@code 0} 至 32 字节，满足 AES-256 字符串密钥长度要求。
     */
    public static String normalizeAesKey(String rawKey) {
        if (StrUtil.isBlank(rawKey)) {
            throw new IllegalArgumentException("AES 密钥不能为空");
        }
        String k = rawKey.trim();
        if (k.length() >= 32) {
            return k.substring(0, 32);
        }
        if (k.length() >= 24) {
            return k.substring(0, 24);
        }
        if (k.length() >= 16) {
            return k.substring(0, 16);
        }
        return StrUtil.padAfter(k, 32, '0');
    }

    /**
     * 加密敏感明文；密钥无效或明文为空时原样返回明文。
     */
    public static String encryptSensitive(String plainText, String aesKeyRaw) {
        if (StrUtil.isBlank(plainText)) {
            return plainText;
        }
        if (StrUtil.isBlank(aesKeyRaw)) {
            return plainText;
        }
        if (plainText.startsWith(CIPHER_PREFIX)) {
            return plainText;
        }
        String key = normalizeAesKey(aesKeyRaw);
        return CIPHER_PREFIX + EncryptUtils.encryptByAes(plainText, key);
    }

    /**
     * 解密；非本工具前缀则视为历史明文直接返回。
     */
    public static String decryptSensitive(String stored, String aesKeyRaw) {
        if (StrUtil.isBlank(stored)) {
            return stored;
        }
        if (StrUtil.isBlank(aesKeyRaw) || !stored.startsWith(CIPHER_PREFIX)) {
            return stored;
        }
        String payload = stored.substring(CIPHER_PREFIX.length());
        try {
            return EncryptUtils.decryptByAes(payload, normalizeAesKey(aesKeyRaw));
        } catch (Exception e) {
            return stored;
        }
    }
}
