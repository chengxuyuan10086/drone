package com.yukong.dronecommon.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * RSA工具类
 */
public class RsaUtils {

    private static final Logger logger = LoggerFactory.getLogger(RsaUtils.class);

    // 从环境变量或配置中心获取RSA密钥，避免硬编码
    public static final String RSA_SECRET = System.getenv().getOrDefault("RSA_SECRET", "blbweb@#$%"); //秘钥
    public static final String RSA_PATH = System.getenv().getOrDefault("RSA_PATH", System.getProperty("user.dir") + "/rsa/");//秘钥保存位置
    public static final String RSA_PUB_KEY_PATH = RSA_PATH + "pubKey.rsa";//公钥路径
    public static final String RSA_PRI_KEY_PATH = RSA_PATH + "priKey.rsa";//私钥路径

    // 使用线程安全的方式初始化密钥
    private static volatile PublicKey publicKey; //公钥
    private static volatile PrivateKey privateKey; //私钥
    
    /**
     * 获取公钥（线程安全）
     */
    public static PublicKey getPublicKey() {
        if (publicKey == null) {
            synchronized (RsaUtils.class) {
                if (publicKey == null) {
                    try {
                        publicKey = getPublicKey(RSA_PUB_KEY_PATH);
                        logger.info("公钥加载成功");
                    } catch (Exception e) {
                        logger.error("公钥加载失败", e);
                        throw new RuntimeException("公钥加载失败", e);
                    }
                }
            }
        }
        return publicKey;
    }
    
    /**
     * 获取私钥（线程安全）
     */
    public static PrivateKey getPrivateKey() {
        if (privateKey == null) {
            synchronized (RsaUtils.class) {
                if (privateKey == null) {
                    try {
                        privateKey = getPrivateKey(RSA_PRI_KEY_PATH);
                        logger.info("私钥加载成功");
                    } catch (Exception e) {
                        logger.error("私钥加载失败", e);
                        throw new RuntimeException("私钥加载失败", e);
                    }
                }
            }
        }
        return privateKey;
    }

    /**
     * 类加载后，生成公钥和私钥文件
     */
    static {
        try {
            // 确保rsa目录存在
            File rsa = new File(RSA_PATH);
            if (!rsa.exists()) {
                if (rsa.mkdirs()) {
                    logger.info("创建RSA密钥目录: {}", RSA_PATH);
                    // 尝试设置目录权限，但不强制要求成功（在Windows上可能失败）
                    try {
                        // 设置目录权限为仅所有者可读写
                        rsa.setReadable(false, false);
                        rsa.setWritable(false, false);
                        rsa.setExecutable(false, false);
                        rsa.setReadable(true, true);
                        rsa.setWritable(true, true);
                        rsa.setExecutable(true, true);
                    } catch (Exception e) {
                        logger.warn("设置RSA目录权限失败（在Windows上可能正常）: {}", e.getMessage());
                    }
                } else {
                    logger.error("无法创建RSA密钥目录: {}", RSA_PATH);
                    // 不抛出异常，让后续操作在需要时处理
                }
            }
            File pubKey = new File(RSA_PUB_KEY_PATH);
            File priKey = new File(RSA_PRI_KEY_PATH);

            // 判断公钥和私钥是否存在
            if (!priKey.exists() || !pubKey.exists()) {
                logger.info("RSA密钥文件不存在，生成新的密钥对");
                try {
                    // 生成新的密钥对
                    RsaUtils.generateKey(RSA_PUB_KEY_PATH, RSA_PRI_KEY_PATH, RSA_SECRET);
                    // 设置私钥文件权限为仅所有者可读写，但不强制要求成功
                    if (priKey.exists()) {
                        try {
                            priKey.setReadable(false, false);
                            priKey.setWritable(false, false);
                            priKey.setReadable(true, true);
                            priKey.setWritable(true, true);
                        } catch (Exception e) {
                            logger.warn("设置私钥文件权限失败（在Windows上可能正常）: {}", e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    logger.error("生成RSA密钥对失败", e);
                    // 不抛出异常，让后续操作在需要时处理
                }
            }

            // 静态初始化块中不直接初始化publicKey和privateKey
            // 而是在getPublicKey()和getPrivateKey()方法中通过双重检查锁定模式初始化
            // 这样可以避免静态初始化块失败导致整个类加载失败
            logger.info("RSA密钥文件准备就绪");
        } catch (Exception ex) {
            logger.error("RSA密钥初始化失败", ex);
            // 不抛出异常，让后续操作在需要时处理
            // 这样可以避免静态初始化块失败导致整个类加载失败
        }
    }

    /**
     * 从文件中读取公钥
     *
     * @param filename 公钥保存路径，相对于classpath
     * @return 公钥对象
     * @throws Exception
     */
    public static PublicKey getPublicKey(String filename) throws Exception {
        byte[] bytes = readFile(filename);
        return getPublicKey(bytes);
    }

    /**
     * 从文件中读取密钥
     *
     * @param filename 私钥保存路径，相对于classpath
     * @return 私钥对象
     * @throws Exception
     */
    public static PrivateKey getPrivateKey(String filename) throws Exception {
        byte[] bytes = readFile(filename);
        return getPrivateKey(bytes);
    }

    /**
     * 获取公钥
     *
     * @param bytes 公钥的字节形式
     * @return
     * @throws Exception
     */
    public static PublicKey getPublicKey(byte[] bytes) throws Exception {
        X509EncodedKeySpec spec = new X509EncodedKeySpec(bytes);
        KeyFactory factory = KeyFactory.getInstance("RSA");
        return factory.generatePublic(spec);
    }

    /**
     * 获取密钥
     *
     * @param bytes 私钥的字节形式
     * @return
     * @throws Exception
     */
    public static PrivateKey getPrivateKey(byte[] bytes) throws Exception {
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(bytes);
        KeyFactory factory = KeyFactory.getInstance("RSA");
        return factory.generatePrivate(spec);
    }

    /**
     * 根据密文，生存rsa公钥和私钥,并写入指定文件
     *
     * @param publicKeyFilename  公钥文件路径
     * @param privateKeyFilename 私钥文件路径
     * @param secret             生成密钥的密文
     * @throws IOException
     * @throws NoSuchAlgorithmException
     */
    public static void generateKey(String publicKeyFilename, String privateKeyFilename, String secret) throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        SecureRandom secureRandom = new SecureRandom(secret.getBytes());
        keyPairGenerator.initialize(2048, secureRandom);
        KeyPair keyPair = keyPairGenerator.genKeyPair();
        // 获取公钥并写出
        byte[] publicKeyBytes = keyPair.getPublic().getEncoded();
        writeFile(publicKeyFilename, publicKeyBytes);
        // 获取私钥并写出
        byte[] privateKeyBytes = keyPair.getPrivate().getEncoded();
        writeFile(privateKeyFilename, privateKeyBytes);
    }

    private static byte[] readFile(String fileName) throws Exception {
        return Files.readAllBytes(new File(fileName).toPath());
    }

    private static void writeFile(String destPath, byte[] bytes) throws IOException {
        File dest = new File(destPath);
        if (!dest.exists()) {
            dest.createNewFile();
        }
        Files.write(dest.toPath(), bytes);
    }

    public static void main(String[] args) {
        logger.debug("Private key: {}", RsaUtils.privateKey);
        logger.debug("Public key: {}", RsaUtils.publicKey);
    }
}