package io.micronaut.coherence.examples;

import com.oracle.coherence.inject.Injectable;
import jakarta.inject.Inject;

import java.io.Serializable;

/**
 * Written in Java: Coherence creates the object when it deserializes it, and Micronaut then injects its fields, which
 * is not possible for a TypeScript class.
 */
public class InjectableBean
        implements Injectable, Serializable {

    @Inject
    private Converter<String, String> converter;

    private String text;

    InjectableBean() {
    }

    public InjectableBean(String text) {
        this.text = text;
    }

    public String getConvertedText() {
        return converter.convert(text);
    }
}
