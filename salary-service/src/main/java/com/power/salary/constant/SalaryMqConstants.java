package com.power.salary.constant;

/**
 * 待遇核算 RabbitMQ 常量。
 */
public final class SalaryMqConstants {

    private SalaryMqConstants() {
    }

    public static final String EXCHANGE = "salary.exchange";
    public static final String QUEUE_CALC = "salary.calc.queue";
    public static final String ROUTING_KEY_CALC = "salary.calc";
}

