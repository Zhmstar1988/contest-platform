package com.contest.common;

import java.util.*;

/**
 * 64-bit SimHash 用于作品查重.
 * 生成 hash 后存储到 Redis ZSet, Hamming distance <= 30 即疑似重复.
 */
public final class SimHashUtil {
    private SimHashUtil() {}
    private static final int BITS = 64;
    /** 相似判定阈值: Hamming distance <= 30 视为相似 */
    public static final int SIMILARITY_THRESHOLD = 30;

    /** 计算 64-bit SimHash 返回 long */
    public static long simHash(String text) {
        if (text == null || text.isEmpty()) return 0L;
        int[] v = new int[BITS];
        for (String word : tokenize(text)) {
            long h = murmur64(word.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            for (int i = 0; i < BITS; i++) {
                if (((h >> i) & 1L) == 1) v[i]++; else v[i]--;
            }
        }
        long res = 0;
        for (int i = 0; i < BITS; i++) if (v[i] > 0) res |= (1L << i);
        return res;
    }

    /** 计算 64-bit SimHash 返回 16 位 hex 字符串 */
    public static String compute64BitHash(String text) {
        return Long.toHexString(simHash(text));
    }

    /** Hamming distance 两个 16-char hex 哈希 */
    public static int hammingDistance(String hex1, String hex2) {
        long a = Long.parseUnsignedLong(hex1, 16);
        long b = Long.parseUnsignedLong(hex2, 16);
        return Long.bitCount(a ^ b);
    }

    /** 两个 hex hash 是否相似 (distance <= 30) */
    public static boolean isSimilar(String hex1, String hex2) {
        return hammingDistance(hex1, hex2) <= SIMILARITY_THRESHOLD;
    }

    /** long 转 hex */
    public static String toHex(long h) { return Long.toHexString(h); }

    private static List<String> tokenize(String text) {
        Map<String, Integer> freq = new HashMap<>();
        for (String t : text.toLowerCase(Locale.ROOT).split("[^a-z0-9\\u4e00-\\u9fa5]+")) {
            if (t.length() >= 2) freq.merge(t, 1, Integer::sum);
        }
        // 简单 TF 加权
        List<String> tokens = new ArrayList<>();
        freq.forEach((k, w) -> {
            for (int i = 0; i < Math.min(w, 5); i++) tokens.add(k);
        });
        return tokens;
    }

    /** MurmurHash64A (seed = 0xcbf29ce484222325L 的 FNV 变体也常用, 这里用标准 MurmurHash3 64-bit) */
    public static long murmur64(byte[] key) {
        long h1 = 0x87c37b91114253d5L;
        long h2 = 0x4cf5ad432745937fL;
        int len = key.length;
        int nblocks = len / 16;
        for (int i = 0; i < nblocks; i++) {
            long k1 = getLittleEndianLong(key, i * 2);
            long k2 = getLittleEndianLong(key, i * 2 + 1);
            k1 *= 0x87c37b91114253d5L; k1 = Long.rotateLeft(k1, 31); k1 *= 0x4cf5ad432745937fL;
            h1 ^= k1; h1 = Long.rotateLeft(h1, 27); h1 += h2; h1 = h1 * 5 + 0x52dce729;
            k2 *= 0x4cf5ad432745937fL; k2 = Long.rotateLeft(k2, 33); k2 *= 0x87c37b91114253d5L;
            h2 ^= k2; h2 = Long.rotateLeft(h2, 31); h2 += h1; h2 = h2 * 5 + 0x38495ab5;
        }
        long k1 = 0, k2 = 0;
        int tailIdx = nblocks * 16;
        switch (len & 15) {
            case 15: k2 ^= ((long)(key[tailIdx + 14] & 0xff)) << 48;
            case 14: k2 ^= ((long)(key[tailIdx + 13] & 0xff)) << 40;
            case 13: k2 ^= ((long)(key[tailIdx + 12] & 0xff)) << 32;
            case 12: k2 ^= ((long)(key[tailIdx + 11] & 0xff)) << 24;
            case 11: k2 ^= ((long)(key[tailIdx + 10] & 0xff)) << 16;
            case 10: k2 ^= ((long)(key[tailIdx + 9] & 0xff)) << 8;
            case 9:  k2 ^= ((long)(key[tailIdx + 8] & 0xff));
                     k2 *= 0x4cf5ad432745937fL; k2 = Long.rotateLeft(k2, 33); k2 *= 0x87c37b91114253d5L; h2 ^= k2;
            case 8:  k1 ^= ((long)(key[tailIdx + 7] & 0xff)) << 56;
            case 7:  k1 ^= ((long)(key[tailIdx + 6] & 0xff)) << 48;
            case 6:  k1 ^= ((long)(key[tailIdx + 5] & 0xff)) << 40;
            case 5:  k1 ^= ((long)(key[tailIdx + 4] & 0xff)) << 32;
            case 4:  k1 ^= ((long)(key[tailIdx + 3] & 0xff)) << 24;
            case 3:  k1 ^= ((long)(key[tailIdx + 2] & 0xff)) << 16;
            case 2:  k1 ^= ((long)(key[tailIdx + 1] & 0xff)) << 8;
            case 1:  k1 ^= ((long)(key[tailIdx] & 0xff));
                     k1 *= 0x87c37b91114253d5L; k1 = Long.rotateLeft(k1, 31); k1 *= 0x4cf5ad432745937fL; h1 ^= k1;
        }
        h1 ^= len; h2 ^= len;
        h1 += h2; h2 += h1;
        h1 = fmix64(h1); h2 = fmix64(h2);
        h1 += h2;
        return h1;
    }

    private static long fmix64(long k) {
        k ^= k >>> 33; k *= 0xff51afd7ed558ccdL; k ^= k >>> 33;
        k *= 0xc4ceb9fe1a85ec53L; k ^= k >>> 33; return k;
    }

    private static long getLittleEndianLong(byte[] data, int blockIndex) {
        int i = blockIndex * 8;
        return ((long)(data[i] & 0xff))
             | ((long)(data[i + 1] & 0xff) << 8)
             | ((long)(data[i + 2] & 0xff) << 16)
             | ((long)(data[i + 3] & 0xff) << 24)
             | ((long)(data[i + 4] & 0xff) << 32)
             | ((long)(data[i + 5] & 0xff) << 40)
             | ((long)(data[i + 6] & 0xff) << 48)
             | ((long)(data[i + 7] & 0xff) << 56);
    }
}
