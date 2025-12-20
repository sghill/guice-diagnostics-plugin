package io.jenkins.plugins.guicediagnostics;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.inject.AbstractModule;
import org.htmlunit.Page;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.TestExtension;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class DiagnosticsRootActionTest {

    @TestExtension
    public static class TestModule extends AbstractModule {}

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
        assertEquals("application/json", p.getWebResponse().getContentType());
    }
}
