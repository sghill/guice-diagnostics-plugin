package io.jenkins.plugins.guicediagnostics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Binding;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.spi.Element;
import com.google.inject.spi.Elements;
import hudson.Extension;
import hudson.ExtensionList;
import hudson.model.RootAction;
import jakarta.servlet.ServletException;
import java.io.IOException;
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
        Injector injector = Jenkins.get().getInjector();
        if (injector != null) {
            for (Module module : modules) {
                List<Element> elements = Elements.getElements(module);
                List<String> bindings = new ArrayList<>();
                for (Element element : elements) {
                    if (element instanceof Binding) {
                        bindings.add(element.toString());
                    }
                }
                moduleInfos.add(new ModuleInfo(module.getClass().getName(), bindings));
            }
        }

        DiagnosticsData data = new DiagnosticsData(moduleInfos);

        ObjectMapper mapper = new ObjectMapper();
        rsp.setContentType("application/json");
        rsp.getWriter().write(mapper.writeValueAsString(data));
    }

    private record ModuleInfo(String name, List<String> bindings) {}

    private record DiagnosticsData(List<ModuleInfo> modules) {}
}
