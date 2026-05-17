package com.bookmanage.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5加密工具类
 * <p>
 * 提供MD5加密功能，用于用户密码加密存储。
 * 使用Java原生的MessageDigest实现，保证与MySQL的MD5()函数结果一致。
 * </p>
 *
 * <p>
 * 注意事项：
 * <ul>
 *     <li>MD5加密是不可逆的，无法通过密文还原明文</li>
 *     <li>生成的密文为32位小写十六进制字符串，与MySQL的MD5()结果格式一致</li>
 *     <li>相同的输入始终产生相同的输出</li>
 * </ul>
 * </p>
 */
public class Md5Utils {

    /**
     * 十六进制字符数组，用于将字节数组转换为十六进制字符串
     */
    private static final char[] HEX_DIGITS = {
            '0', '1', '2', '3', '4', '5', '6', '7',
            '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'
    };

    /**
     * 对字符串进行MD5加密
     * <p>
     * 将输入字符串转换为UTF-8字节数组后进行MD5摘要运算，
     * 最终返回32位小写十六进制字符串。
     * 该结果与MySQL数据库中的MD5()函数产生的结果完全一致。
     * </p>
     *
     * @param str 需要加密的原始字符串
     * @return 32位小写十六进制的MD5密文，如果输入为null则返回null
     */
    public static String md5(String str) {
        if (str == null) {
            return null;
        }
        try {
            // 获取MD5摘要算法实例
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 使用UTF-8编码将字符串转为字节数组并执行摘要运算
            byte[] digest = md.digest(str.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            // 将字节数组转换为十六进制字符串
            return toHexString(digest);
        } catch (NoSuchAlgorithmException e) {
            // MD5算法在所有Java平台上都可用，理论上不会抛出此异常
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    /**
     * 将字节数组转换为十六进制字符串
     * <p>
     * 每个字节转换为两个十六进制字符，高4位和低4位分别转换。
     * </p>
     *
     * @param bytes 字节数组
     * @return 十六进制字符串（小写）
     */
    private static String toHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // 取高4位对应的十六进制字符
            sb.append(HEX_DIGITS[(b >> 4) & 0x0F]);
            // 取低4位对应的十六进制字符
            sb.append(HEX_DIGITS[b & 0x0F]);
        }
        return sb.toString();
    }
}
