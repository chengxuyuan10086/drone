package com.yukong.dronecommon.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.PrivateKey;
import java.security.PublicKey;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RsaUtils工具类测试
 */
@ExtendWith(MockitoExtension.class)
class RsaUtilsTest {

    /**
     * 测试RSA密钥初始化
     */
    @Test
    void testRsaKeyInitialization() {
        // 测试公钥初始化
        PublicKey publicKey = RsaUtils.getPublicKey();
        assertNotNull(publicKey, "公钥初始化失败");

        // 测试私钥初始化
        PrivateKey privateKey = RsaUtils.getPrivateKey();
        assertNotNull(privateKey, "私钥初始化失败");
    }

    /**
     * 测试密钥获取的线程安全性
     */
    @Test
    void testKeyRetrievalThreadSafety() {
        // 多线程并发获取密钥，测试线程安全性
        Runnable keyRetrievalTask = () -> {
            PublicKey publicKey = RsaUtils.getPublicKey();
            assertNotNull(publicKey, "公钥获取失败");

            PrivateKey privateKey = RsaUtils.getPrivateKey();
            assertNotNull(privateKey, "私钥获取失败");
        };

        // 创建多个线程并发执行
        Thread[] threads = new Thread[5];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(keyRetrievalTask);
            threads[i].start();
        }

        // 等待所有线程执行完成
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fail("线程执行被中断: " + e.getMessage());
            }
        }

        // 再次验证密钥是否可用
        assertNotNull(RsaUtils.getPublicKey(), "公钥获取失败");
        assertNotNull(RsaUtils.getPrivateKey(), "私钥获取失败");
    }
}
