package pl.piomin.services.controller;

import org.springframework.boot.resttestclient.autoconfigure.RestTestClientBuilderCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ReactorClientHttpRequestFactory;

import java.lang.reflect.Method;
import java.time.Duration;

@TestConfiguration
class LongReadTimeoutConfig {

    @Bean
    RestTestClientBuilderCustomizer longReadTimeoutCustomizer() {
        return builder -> {
            try {
                ReactorClientHttpRequestFactory factory = new ReactorClientHttpRequestFactory();
                factory.setReadTimeout(Duration.ofSeconds(120));
                Class<?> cls = builder.getClass();
                while (cls != null) {
                    try {
                        Method m = cls.getDeclaredMethod("setClientHttpRequestFactory",
                                ClientHttpRequestFactory.class);
                        m.setAccessible(true);
                        m.invoke(builder, factory);
                        return;
                    } catch (NoSuchMethodException ex) {
                        cls = cls.getSuperclass();
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
    }
}
