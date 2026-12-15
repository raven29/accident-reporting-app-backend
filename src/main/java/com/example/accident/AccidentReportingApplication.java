package com.example.accident;

import com.fasterxml.jackson.databind.deser.std.StdScalarDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.io.IOException;

@SpringBootApplication
public class AccidentReportingApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccidentReportingApplication.class, args);
    }

    /** Trims all incoming JSON strings before validation. */
    @Bean
    public SimpleModule trimStringsModule() {
        SimpleModule module = new SimpleModule();
        module.addDeserializer(String.class, new StdScalarDeserializer<String>(String.class) {
            @Override
            public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String v = p.getValueAsString();
                return v == null ? null : v.trim();
            }
        });
        return module;
    }
}
