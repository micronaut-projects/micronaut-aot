package example.configurer;

import io.micronaut.context.ApplicationContextBuilder;
import io.micronaut.context.ApplicationContextConfigurer;
import io.micronaut.context.annotation.ContextConfigurer;

//tag::class[]
@ContextConfigurer
public class MyConfigurer implements ApplicationContextConfigurer {
    @Override
    public void configure(ApplicationContextBuilder context) {
        context.environmentPropertySource(false);
    }
}
//end::class[]
