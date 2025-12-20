package io.jenkins.plugins.guicediagnostics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        Page p = wc.goTo("guice-diagnostics", "application/json");

        String json = p.getWebResponse().getContentAsString();

        assertTrue(json.contains("\"modules\":"), "JSON should contain 'modules' key");
        assertTrue(json.contains(TestModule.class.getName()), "JSON should contain the TestModule class name");
        assertEquals("application/json", p.getWebResponse().getContentType());
    }
}
