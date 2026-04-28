package com.school.mgmt.config;

import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson LocalDateTime 全局格式化。
 *
 * 为什么需要这个:application.yml 里 spring.jackson.date-format 只对 java.util.Date 生效,
 * 不影响 java.time.LocalDateTime —— 后者由 jackson-datatype-jsr310 模块处理,默认输出 ISO-8601
 * (带 'T' 的 "2026-04-28T14:30:00")。统一显示为 "2026-04-28 14:30:00" 需要这里全局配。
 *
 * 配上之后所有 DTO 里的 LocalDateTime 字段都按这个格式序列化和反序列化,无需 @JsonFormat 注解。
 */
@Configuration
public class JacksonConfig {

    private static final DateTimeFormatter LDT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer localDateTimeCustomizer() {
        return builder -> builder
                .serializerByType(LocalDateTime.class, new LocalDateTimeSerializer(LDT_FMT))
                .deserializerByType(LocalDateTime.class, new LocalDateTimeDeserializer(LDT_FMT));
    }
}
