package com.contest.common;

import java.util.*;

/**
 * 64-bit SimHash 用于作品查重.
 * 生成 hash 后存储到 Redis ZSet, Hamming distance <= 30 即疑似重复.
 */
public final class SimHashUtil {
    private SimHashUtil() {}
    private static final int BITS = 64;

    public static long simHash(String text) {
        if (text == null || text.isEmpty()) return 0L;
        int[] v = new int[BITS];
        for (String word : tokenize(text)) {
            long h = murmur64(word.getBytes());
            for (int i = 0; i < BITS; i++) {
                if (((h >> i) & 1L) == 1) v[i]++; else v[i]--;
            }
        }
        long res = 0;
        for (int i = 0; i < BITS; i++) if (v[i] > 0) res |= (1L << i);
        return res;
    }

    public static int hammingDistance(long a, long b) {
        return Long.bitCount(a ^ b);
    }

    public static String toHex(long h) { return Long.toHexString(h); }

    private static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        for (String t : text.toLowerCase(Locale.ROOT).split("[^a-z0-9\\u4e00-\\u9fa5]+")) {
            if (t.length() >= 2) tokens.add(t);
        }
        return tokens;
    }

    private static long murmur64(byte[] data) {
        long h = 0xcbf29ce484222325L;
        for (byte b : data) { h ^= (b & 0xff); h *= 0x100000001b3L; }
        return h;
    }
}
