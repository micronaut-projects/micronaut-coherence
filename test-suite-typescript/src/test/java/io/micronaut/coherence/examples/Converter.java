package io.micronaut.coherence.examples;

/**
 * A service that converts values.
 *
 * @param <F> the type to convert from
 * @param <T> the type to convert to
 */
/**
 * The service that is injected into {@link InjectableBean}.
 *
 * @param <F> The type to convert from
 * @param <T> The type to convert to
 */
public interface Converter<F, T> {
    T convert(F value);
}
