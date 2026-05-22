package com.power.common.util;

/**
 * ID 生成工具（默认 workerId=1, datacenterId=1）。
 */
public final class IdUtil {

    private static final IdWorker ID_WORKER = new IdWorker(1, 1);

    private IdUtil() {
    }

    public static long nextId() {
        return ID_WORKER.nextId();
    }
}

