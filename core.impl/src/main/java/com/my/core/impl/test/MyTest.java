package com.my.core.impl.test;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;

@Component
public class MyTest {

    private static final String CLASS_PATH = "com.example.core.test3.TargetClass";

    @Activate
    @Modified
    protected void activate() throws ClassNotFoundException {
        Class.forName("com.example.core.test1.TargetClass");    // OK
        // I don't know how, but it somehow understands and imports it
        final String CLASS_PATH_LOCAL_CONST = "com.example.core.test2.TargetClass";
        Class.forName(CLASS_PATH_LOCAL_CONST);  // OK (same)
        Class.forName(CLASS_PATH);              // OK (same)
        // Maybe it's scanning and finding compile-defined constructs of Class.forName()

        String CLASS_PATH_LOCAL_VAR = "com.example.core.test4.TargetClass";
        Class.forName(CLASS_PATH_LOCAL_VAR);    // Exception: java.lang.ClassNotFoundException
    }
}
