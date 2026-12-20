package org.jenkinsci.plugins.scriptler.util;

import edu.umd.cs.findbugs.annotations.NonNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.sf.json.JSONObject;
import org.jenkinsci.plugins.scriptler.config.Parameter;
import org.kohsuke.stapler.StaplerRequest2;

public final class UIHelper {

    private UIHelper() {}

    /**
     * Extracts the parameters from the given request
     *
     * @param json
     *            the request potentially containing parameters
     * @return parameters - might be an empty array, but never <code>null</code>.
     */
    @NonNull
    public static List<Parameter> extractParameters(JSONObject json) {
        final JSONObject defineParams = json.optJSONObject("defineParams");
        if (defineParams == null || defineParams.isNullObject()) {
            // no parameters defined
            return List.of();
        }

        final List<Object> argsArray = Optional.<List<Object>>ofNullable(defineParams.optJSONArray("parameters"))
                .orElseGet(() -> {
                    JSONObject argsObj = defineParams.optJSONObject("parameters");
                    if (argsObj == null) {
                        return List.of();
                    }
                    return List.of(argsObj);
                });
        return mapJsonArray(argsArray, Parameter::new);
    }

    /**
     * Extracts parameters from a raw form submission that did not go through
     * Jenkins' structured form submission (for example Ctrl+Return from the
     * CodeMirror editor). The run-script form posts repeated {@code name} and
     * {@code value} inputs inside the {@code defineParams} optional block.
     *
     * @param req
     *            the request containing the raw form fields
     * @return parameters - might be an empty array, but never <code>null</code>.
     */
    @NonNull
    public static List<Parameter> extractRawParameters(StaplerRequest2 req) {
        if (req.getParameter("defineParams") == null) {
            return List.of();
        }
        final String[] names = req.getParameterValues("name");
        if (names == null) {
            return List.of();
        }
        final String[] values = req.getParameterValues("value");
        final List<Parameter> parameters = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            final String name = names[i];
            if (name == null || name.isBlank()) {
                continue;
            }
            final String value = values != null && i < values.length ? values[i] : "";
            parameters.add(new Parameter(name, value));
        }
        return parameters;
    }

    private static <T> List<T> mapJsonArray(List<Object> array, Function<JSONObject, T> mapper) {
        return array.stream()
                .filter(JSONObject.class::isInstance)
                .map(JSONObject.class::cast)
                .map(mapper)
                .toList();
    }
}
