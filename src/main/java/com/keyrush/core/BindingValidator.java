package com.keyrush.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Finds unbound or clashing controls. Keys are identified by their Minecraft key names. */
public final class BindingValidator {
    public static final String UNBOUND = "key.keyboard.unknown";

    private BindingValidator() {
    }

    /**
     * @param training key name for each action, in Action order
     * @param toggle   key name of the KEYRUSH toggle
     * @return human readable problems; empty when everything is fine
     */
    public static List<String> problems(List<String> training, String toggle) {
        List<String> problems = new ArrayList<>();
        Map<String, List<String>> users = new LinkedHashMap<>();
        for (Action action : Action.values()) {
            String key = training.get(action.ordinal());
            if (UNBOUND.equals(key)) {
                problems.add(action.label() + " is not bound.");
            } else {
                users.computeIfAbsent(key, k -> new ArrayList<>()).add(action.label());
            }
        }
        users.forEach((key, labels) -> {
            if (labels.size() > 1) {
                problems.add(String.join(" and ", labels) + " share the same key.");
            }
        });
        if (users.containsKey(toggle)) {
            problems.add("Toggle KEYRUSH Training uses the same key as "
                    + String.join(" and ", users.get(toggle)) + ".");
        }
        return problems;
    }
}
