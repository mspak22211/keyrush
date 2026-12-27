package com.keyrush.core;

/** Full mouse button names. GLFW codes are zero-based, so code 3 is Mouse Button 4. */
public final class MouseNames {
    private MouseNames() {
    }

    public static String of(int glfwButton) {
        return switch (glfwButton) {
            case 0 -> "LEFT MOUSE BUTTON";
            case 1 -> "RIGHT MOUSE BUTTON";
            case 2 -> "MIDDLE MOUSE BUTTON";
            default -> "MOUSE BUTTON " + (glfwButton + 1);
        };
    }
}
