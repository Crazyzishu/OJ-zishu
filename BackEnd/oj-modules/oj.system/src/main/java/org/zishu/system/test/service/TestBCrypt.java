package org.zishu.system.test.service;

import org.zishu.system.utils.BCryptUtils;

public class TestBCrypt  {
    public static void main(String[] args) {
        String password = "admin123";
        String encrypted = BCryptUtils.encryptPassword(password);
        System.out.println("原密码：" + password);
        System.out.println("加密后：" + encrypted);
    }
}