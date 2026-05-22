package com.power.salary.config;

import com.power.salary.constant.SalaryMqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 基础配置。
 */
@Configuration
public class RabbitConfig {

    @Bean
    public DirectExchange salaryExchange() {
        return new DirectExchange(SalaryMqConstants.EXCHANGE, true, false);
    }

    @Bean
    public Queue salaryCalcQueue() {
        return new Queue(SalaryMqConstants.QUEUE_CALC, true);
    }

    @Bean
    public Binding salaryCalcBinding(DirectExchange salaryExchange, Queue salaryCalcQueue) {
        return BindingBuilder.bind(salaryCalcQueue).to(salaryExchange).with(SalaryMqConstants.ROUTING_KEY_CALC);
    }
}

