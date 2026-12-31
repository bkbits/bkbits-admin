package com.bkbits.auth;

import java.util.concurrent.atomic.AtomicInteger;

class LoginCounter {
    private static final AtomicInteger loginUserCounter = new AtomicInteger(0);

    public static int getTotal() {
        return loginUserCounter.get();
    }

    public static void init(int total) {
        loginUserCounter.set(total);
    }

    public static void doLogin() {
        loginUserCounter.incrementAndGet();
    }

    public static void doLogout() {
        loginUserCounter.decrementAndGet();
    }
}
