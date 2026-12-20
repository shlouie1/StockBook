package io.github.shlouie1;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;


@Configuration
@ComponentScan(basePackageClasses = InitializeValues.class)

public class ValuesBean {
    @Bean
    public InitializeValues getLastName() {
        return new InitializeValues();
    }
}
