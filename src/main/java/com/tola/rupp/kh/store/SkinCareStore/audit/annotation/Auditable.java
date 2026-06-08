package com.tola.rupp.kh.store.SkinCareStore.audit.annotation;

import com.tola.rupp.kh.store.SkinCareStore.common.enums.AuditActions;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {

    AuditActions actions();

    String module();

    String description();

}
