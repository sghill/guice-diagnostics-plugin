package io.jenkins.plugins.guicediagnostics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Binding;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.spi.DefaultBindingScopingVisitor;
import com.google.inject.spi.Element;
import com.google.inject.spi.Elements;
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
        Injector injector = Jenkins.get().getInjector();
        if (injector != null) {
            for (Module module : modules) {
                List<Element> elements = Elements.getElements(module);
                List<BindingInfo> bindings = new ArrayList<>();
                for (Element element : elements) {
                    if (element instanceof Binding) {
                        Binding<?> binding = (Binding<?>) element;
                        String scope = binding.acceptScopingVisitor(new DefaultBindingScopingVisitor<>() {
                            @Override
                            public String visitScope(com.google.inject.Scope scope) {
                                return scope.toString();
                            }

                            @Override
                            public String visitScopeAnnotation(
                                    Class<? extends java.lang.annotation.Annotation> scopeAnnotation) {
                                return scopeAnnotation.getName();
                            }
                        });
                        bindings.add(new BindingInfo(
                                binding.getKey().toString(),
                                scope,
                                binding.getSource().toString()));
                    }
                }
                moduleInfos.add(new ModuleInfo(module.getClass().getName(), bindings));
            }
        }

        DiagnosticsData data = new DiagnosticsData(moduleInfos);

        rsp.setContentType("application/json");
        rsp.setCharacterEncoding("utf-8");
        try (OutputStream os = rsp.getOutputStream()) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.writeValue(os, data);
        }
    }

    private record BindingInfo(String key, String scope, String source) {}

    private record ModuleInfo(String name, List<BindingInfo> bindings) {}

    private record DiagnosticsData(List<ModuleInfo> modules) {}
}
