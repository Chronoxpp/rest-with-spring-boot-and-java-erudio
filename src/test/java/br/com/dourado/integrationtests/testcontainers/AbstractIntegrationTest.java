package br.com.dourado.integrationtests.testcontainers;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.lifecycle.Startables;
import org.testcontainers.mysql.MySQLContainer;

import java.util.stream.Stream;

@ContextConfiguration(initializers = AbstractIntegrationTest.Initializer.class)
public class AbstractIntegrationTest
{
    static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext>
    {
        static MySQLContainer mysql = new MySQLContainer("mysql:9.7");

        private static void startContainers()
        {
            Startables.deepStart(Stream.of(mysql)).join();
        }

        @Override
        public void initialize(ConfigurableApplicationContext applicationContext)
        {
            startContainers();
        }
    }
}
