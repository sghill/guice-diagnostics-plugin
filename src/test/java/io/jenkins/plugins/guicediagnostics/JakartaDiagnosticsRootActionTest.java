package io.jenkins.plugins.guicediagnostics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import jakarta.inject.Named;
import jakarta.inject.Qualifier;
import jakarta.inject.Singleton;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.stream.StreamSupport;
import org.htmlunit.Page;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.TestExtension;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class JakartaDiagnosticsRootActionTest {

    @Qualifier
    @Retention(RetentionPolicy.RUNTIME)
    public @interface TestQualifier {}

    @TestExtension
    public static class TestProvidesModule extends AbstractModule {
        @Provides
        @Singleton
        public Long providesLong() {
            return 456L;
        }

        @Provides
        @Named("abc")
        public static String providesString() {
            return "xyz";
        }

        @Provides
        @TestQualifier
        public static Character providesCharacter() {
            return 'a';
        }
    }

    @Test
    void testGetGuiceDiagnostics(JenkinsRule r) throws Exception {
        JenkinsRule.WebClient wc = r.createWebClient();
        wc.getOptions().setThrowExceptionOnFailingStatusCode(false);
        wc.getOptions().setPrintContentOnFailingStatusCode(false);
        Page p = wc.goTo("guice-diagnostics", "application/json");

        String json = p.getWebResponse().getContentAsString();

        assertEquals("application/json", p.getWebResponse().getContentType());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);
        JsonNode modules = root.get("modules");

        JsonNode testModule = StreamSupport.stream(modules.spliterator(), false)
                .filter(m -> m.get("name").asText().equals(TestProvidesModule.class.getName()))
                .findFirst()
                .orElse(null);

        assertThat(testModule).as("TestProvidesModule should be in the output").isNotNull();

        JsonNode bindings = testModule.get("bindings");
        assertThat(bindings).as("Bindings should not be null").isNotNull();
        assertThat(bindings.isArray()).as("Bindings should be an array").isTrue();

        // Verify Singleton annotation is reported correctly
        JsonNode longBinding = StreamSupport.stream(bindings.spliterator(), false)
                .filter(b -> b.get("key").asText().equals("Key[type=java.lang.Long, annotation=[none]]"))
                .findFirst()
                .orElse(null);
        assertThat(longBinding).as("Binding for Long should exist").isNotNull();
        assertThat(longBinding.get("scope").asText())
                .as("Scope for Long should be Singleton")
                .isEqualTo(com.google.inject.Singleton.class.getName());

        // Verify Named annotation is reported correctly
        JsonNode stringBinding = StreamSupport.stream(bindings.spliterator(), false)
                .filter(b -> b.get("key")
                        .asText()
                        .equals("Key[type=java.lang.String, annotation=@com.google.inject.name.Named(\"abc\")]"))
                .findFirst()
                .orElse(null);
        assertThat(stringBinding)
                .as("Binding for String with @Named should exist")
                .isNotNull();

        // Verify custom Qualifier annotation is reported correctly
        JsonNode charBinding = StreamSupport.stream(bindings.spliterator(), false)
                .filter(b -> b.get("key")
                        .asText()
                        .equals("Key[type=java.lang.Character, annotation=@"
                                + TestQualifier.class.getCanonicalName()
                                + "]"))
                .findFirst()
                .orElse(null);
        assertThat(charBinding)
                .as("Binding for Character with @TestQualifier should exist")
                .isNotNull();
    }
}
