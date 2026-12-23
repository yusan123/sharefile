package com.yu.util;

import cn.dev33.satoken.secure.BCrypt;

/**
 * 口令哈希生成工具：传入口令输出BCrypt哈希，用于替换application.yml中对应的*-password-hash配置
 */
public class GenHash {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("用法: java -cp <classpath> com.yu.util.GenHash <口令>");
            return;
        }
        System.out.println(BCrypt.hashpw(args[0]));
    }
}
