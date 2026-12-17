package org.example.dianshang.utils;

public class RegexPatterns {
    /**
     * 手机号正则
     */
    //- `^1`：必须以 1 开头
    //- `[3-9]`：第二位是 3~9（覆盖 13/14/15/16/17/18/19 所有手机号段）
    //- `\\d{9}`：后面紧跟 9 位数字，整体一共 11 位
    public static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    /**
     * 邮箱正则
     */
    public static final String EMAIL_REGEX = "^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$";
    /**
     * 密码正则。4~32位的字母、数字、下划线
     */
    public static final String PASSWORD_REGEX = "^\\w{4,32}$";
    /**
     * 验证码正则, 6位数字或字母
     */
    public static final String VERIFY_CODE_REGEX = "^[a-zA-Z\\d]{6}$";

}
