package com.test.utils;

/**
 * 字符串工具类，包含回文判断、元音统计、字符串反转功能
 */
public class StringUtils {
    // 元音字母集合（含大小写）
    private static final String VOWELS = "aeiouAEIOU";

    /**
     * 判断字符串是否为回文（正读和反读一致，忽略空字符串和null）
     * @param str 待判断字符串
     * @return 是回文返回true，否则返回false；null返回false
     */
    public static boolean isPalindrome(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        // 去除字符串中的非字母数字字符（可选，题目未明确，此处按纯字符匹配）
        int left = 0;
        int right = str.length() - 1;
        while (left < right) {
            if (str.charAt(left) != str.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    /**
     * 统计字符串中元音字母的数量（a/e/i/o/u，含大小写）
     * @param str 待统计字符串
     * @return 元音字母个数；null或空字符串返回0
     */
    public static int countVowels(String str) {
        if (str == null || str.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (char c : str.toCharArray()) {
            if (VOWELS.indexOf(c) != -1) {
                count++;
            }
        }
        return count;
    }

    /**
     * 反转字符串
     * @param str 待反转字符串
     * @return 反转后的字符串；null返回null，空字符串返回空
     */
    public static String reverseString(String str) {
        if (str == null) {
            return null;
        }
        return new StringBuilder(str).reverse().toString();
    }
}