package com.yukong.dronecommon.util;

import java.util.Base64;

/**
 * Base64工具类
 */
public class Base64Util {
    
    /**
     * 编码
     *
     * @param bytes 待编码字节数组
     * @return 编码后的字符串
     */
    public static String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }
    
    /**
     * 解码
     *
     * @param str 待解码字符串
     * @return 解码后的字节数组
     */
    public static byte[] decode(String str) {
        return Base64.getDecoder().decode(str);
    }
}