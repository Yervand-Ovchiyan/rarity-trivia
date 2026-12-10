package com.ovchiyan.raritytrivia.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * The setup for GameService unit tests: the Spring context with no web server,
 * the test profile, and the test beans. GameService comes from Spring, so its
 * constructor can change in version 2 without breaking these tests.
 * It uses its own in memory database, apart from the acceptance tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@SpringBootTest(webEnvironment = WebEnvironment.NONE,
        properties = "spring.datasource.url=jdbc:h2:mem:howrare-service-test;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Import(TestGameConfig.class)
public @interface ServiceTest {
}
