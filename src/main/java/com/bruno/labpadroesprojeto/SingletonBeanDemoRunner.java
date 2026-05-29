package com.bruno.labpadroesprojeto;

import com.bruno.labpadroesprojeto.service.ClienteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * Demonstração didática do padrão Singleton no Spring:
 * por padrão, beans gerenciados pelo container têm escopo singleton.
 */
@Component
public class SingletonBeanDemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SingletonBeanDemoRunner.class);

    private final ApplicationContext context;

    public SingletonBeanDemoRunner(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(String... args) {
        ClienteService a = context.getBean(ClienteService.class);
        ClienteService b = context.getBean(ClienteService.class);
        log.info("Singleton demo - ClienteService: a==b? {} (a={}, b={})", (a == b), System.identityHashCode(a), System.identityHashCode(b));
    }
}

