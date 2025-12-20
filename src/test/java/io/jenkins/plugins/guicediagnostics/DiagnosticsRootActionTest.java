package io.jenkins.plugins.guicediagnostics;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import org.htmlunit.Page;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.TestExtension;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class DiagnosticsRootActionTest {

    @TestExtension
    public static class TestModule extends AbstractModule {}

    @TestExtension
    public static class TestProvidesModule extends AbstractModule {
        @Provides
        public Integer providesInteger() {
            return 123;
        }

        @Provides
        @Singleton
        public Long providesLong() {
            return 456L;
        }

        @Provides
        public static Double providesDouble() {
            return 789.0;
        }

        @Provides
        @Named("abc")
        public static String providesString() {
            return "xyz";
        }
    }

    @Test
    void testGetGuiceDiagnostics(JenkinsRule r) throws Exception {
        JenkinsRule.WebClient wc = r.createWebClient();
        wc.getOptions().setThrowExceptionOnFailingStatusCode(false);
        wc.getOptions().setPrintContentOnFailingStatusCode(false);
        Page p = wc.goTo("guice-diagnostics", "application/json");

        String json = p.getWebResponse().getContentAsString();

        assertThatJson(json).node("modules").isArray();
        assertThatJson(json).inPath("modules").isArray().isNotEmpty();
        assertThatJson(json).node("modules[0].name").isEqualTo(TestModule.class.getName());
        assertThatJson(json).node("modules[1].name").isEqualTo(TestProvidesModule.class.getName());
        assertThatJson(json).inPath("modules[1].bindings").isArray().isNotEmpty();
        assertEquals("application/json", p.getWebResponse().getContentType());
    }
}
