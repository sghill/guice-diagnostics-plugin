package io.jenkins.plugins.guicediagnostics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.inject.Module;
import hudson.Extension;
import hudson.ExtensionList;
import hudson.model.RootAction;
import jakarta.servlet.ServletException;
import java.io.IOException;
import jenkins.model.Jenkins;
import org.kohsuke.stapler.StaplerRequest2;
import org.kohsuke.stapler.StaplerResponse2;

@Extension
public class DiagnosticsRootAction implements RootAction {

    @Override
    public String getIconFileName() {
        return null;
    }

    @Override
    public String getDisplayName() {
        return "Guice Diagnostics";
    }

    @Override
    public String getUrlName() {
        return "guice-diagnostics";
    }

    public void doIndex(StaplerRequest2 req, StaplerResponse2 rsp) throws IOException, ServletException {
        Jenkins.get().checkPermission(Jenkins.ADMINISTER);

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();
        ArrayNode modulesArray = root.putArray("modules");

        ExtensionList<Module> modules = ExtensionList.lookup(Module.class);
        for (Module module : modules) {
            ObjectNode moduleNode = modulesArray.addObject();
            moduleNode.put("name", module.getClass().getName());
        }

        rsp.setContentType("application/json");
        rsp.getWriter().write(mapper.writeValueAsString(root));
    }
}
