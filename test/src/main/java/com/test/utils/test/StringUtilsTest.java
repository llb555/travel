package com.test.utils.test;

import com.test.utils.StringUtils;
import org.junit.Test;

import static junit.framework.TestCase.*;

/**
 * StringUtils工具类的JUnit 5测试类，覆盖所有测试要求
 */
public class StringUtilsTest {

    // ==================== isPalindrome 方法测试 ====================
    /**
     * 1. 通过性测试：合法回文字符串
     */
    @Test
    public isPalindrome_ValidPalindrome_ReturnsTrue() {
        assertTrue(StringUtils.isPalindrome("abba"));
        assertTrue(StringUtils.isPalindrome("racecar"));
        assertTrue(StringUtils.isPalindrome("A")); // 单字符
        assertTrue(StringUtils.isPalindrome("12321")); // 含数字
    }

    /**
     * 2. 失效性测试：非回文字符串
     */
    @Test
    void isPalindrome_InvalidPalindrome_ReturnsFalse() {
        assertFalse(StringUtils.isPalindrome("abc"));
        assertFalse(StringUtils.isPalindrome("hello"));
        assertFalse(StringUtils.isPalindrome("1234"));
    }

    /**
     * 3. 边界测试：null、空字符串、特殊字符
     */
    @Test
    void isPalindrome_BoundaryCases_ReturnsFalse() {
        assertFalse(StringUtils.isPalindrome(null)); // null
        assertFalse(StringUtils.isPalindrome("")); // 空字符串
        assertFalse(StringUtils.isPalindrome(" ")); // 空格
        assertFalse(StringUtils.isPalindrome("!@#$")); // 特殊字符
    }

    /**
     * 4. 参数化测试：多个回文字符串批量测试
     */
    @ParameterizedTest
    @ValueSource(strings = {"level", "madam", "112211", "Aa", "xyzzyx"})
    void isPalindrome_ParameterizedValidCases_ReturnsTrue(String str) {
        assertTrue(StringUtils.isPalindrome(str));
    }

    // ==================== countVowels 方法测试 ====================
    /**
     * 1. 通过性测试：含元音的字符串
     */
    @Test
    void countVowels_WithVowels_ReturnsCorrectCount() {
        assertEquals(2, StringUtils.countVowels("apple")); // a,e
        assertEquals(3, StringUtils.countVowels("AEIOU")); // 大写
        assertEquals(4, StringUtils.countVowels("hello world")); // e,o,o,i
        assertEquals(1, StringUtils.countVowels("xyzA")); // 末尾元音
    }

    /**
     * 2. 失效性测试：无元音的字符串
     */
    @Test
    void countVowels_NoVowels_ReturnsZero() {
        assertEquals(0, StringUtils.countVowels("bcdfg"));
        assertEquals(0, StringUtils.countVowels("12345"));
        assertEquals(0, StringUtils.countVowels("!@#$%"));
    }

    /**
     * 3. 边界测试：null、空字符串
     */
    @Test
    void countVowels_BoundaryCases_ReturnsZero() {
        assertEquals(0, StringUtils.countVowels(null));
        assertEquals(0, StringUtils.countVowels(""));
        assertEquals(0, StringUtils.countVowels(" ")); // 空格（非元音）
    }

    // ==================== reverseString 方法测试 ====================
    /**
     * 1. 通过性测试：合法字符串反转
     */
    @Test
    void reverseString_ValidString_ReturnsReversed() {
        assertEquals("abba", StringUtils.reverseString("abba"));
        assertEquals("dcba", StringUtils.reverseString("abcd"));
        assertEquals("12345", StringUtils.reverseString("54321"));
        assertEquals("Hello", StringUtils.reverseString("olleH"));
    }

    /**
     * 2. 失效性测试：无（反转无失效场景，仅验证异常输入）
     */
    @Test
    void reverseString_InvalidInput_HandlesCorrectly() {
        // 无明确失效场景，验证特殊输入处理
        assertEquals("", StringUtils.reverseString(""));
        assertEquals("   ", StringUtils.reverseString("   ")); // 空格反转
    }

    /**
     * 3. 边界测试：null、空字符串、单字符
     */
    @Test
    void reverseString_BoundaryCases_ReturnsCorrect() {
        assertNull(StringUtils.reverseString(null)); // null返回null
        assertEquals("", StringUtils.reverseString("")); // 空字符串
        assertEquals("A", StringUtils.reverseString("A")); // 单字符
        assertEquals("!@#", StringUtils.reverseString("#@!")); // 特殊字符
    }
}