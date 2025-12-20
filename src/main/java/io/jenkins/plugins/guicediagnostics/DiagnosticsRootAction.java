package io.jenkins.plugins.guicediagnostics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Module;
import hudson.Extension;
import hudson.ExtensionList;
import hudson.model.RootAction;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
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

        ExtensionList<Module> modules = ExtensionList.lookup(Module.class);
        List<ModuleInfo> moduleInfos = new ArrayList<>();
        for (Module module : modules) {
            moduleInfos.add(new ModuleInfo(module.getClass().getName()));
        }

        DiagnosticsData data = new DiagnosticsData(moduleInfos);

        rsp.setContentType("application/json");
        rsp.setCharacterEncoding("utf-8");
        try (OutputStream os = rsp.getOutputStream()) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.writeValue(os, data);
        }
    }

    private record ModuleInfo(String name) {}

    private record DiagnosticsData(List<ModuleInfo> modules) {}
}
