package com.example.malldemo.auth;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
/**
 * 标记接口需要的角色，可以标在方法上，也可以标在类上（标在类上表示该类所有方法都要）。
 * RetentionPolicy.RUNTIME 必须保留，否则拦截器运行时用反射读不到这个注解。
 */
@Target({ElementType.METHOD,ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    String value();


}
