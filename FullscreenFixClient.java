package dev.fullscreenfix;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

/**
 * Verhindert, dass Minecraft im Vollbild minimiert wird, wenn man auf einen
 * zweiten Monitor / ein anderes Programm klickt.
 *
 * 1) GLFW_AUTO_ICONIFY wird abgeschaltet.
 * 2) Echtes (exklusives) Vollbild wird in "Borderless Fullscreen" umgewandelt:
 *    ein rahmenloses Fenster in Monitorgröße. Solche Fenster werden von
 *    Windows/Treibern nie minimiert, wenn sie den Fokus verlieren.
 * Beim Verlassen des Vollbilds (F11) wird der Fensterrahmen wieder aktiviert.
 */
public class FullscreenFixClient implements ClientModInitializer {

    private boolean borderless = false;
    private int bx, by, bw, bh;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
    }

    private void tick() {
        long window = GLFW.glfwGetCurrentContext();
        if (window == 0L) {
            return;
        }

        GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_AUTO_ICONIFY, GLFW.GLFW_FALSE);

        long monitor = GLFW.glfwGetWindowMonitor(window);
        if (monitor != 0L) {
            // Echtes Vollbild erkannt -> in Borderless umwandeln.
            GLFWVidMode mode = GLFW.glfwGetVideoMode(monitor);
            if (mode == null) {
                return;
            }
            int[] mx = new int[1];
            int[] my = new int[1];
            GLFW.glfwGetMonitorPos(monitor, mx, my);

            bx = mx[0];
            by = my[0];
            bw = mode.width();
            bh = mode.height();

            GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_FALSE);
            GLFW.glfwSetWindowMonitor(window, 0L, bx, by, bw, bh, GLFW.GLFW_DONT_CARE);
            borderless = true;
            return;
        }

        if (borderless) {
            // Prüfen, ob das Fenster noch unser Borderless-Fenster ist.
            int[] x = new int[1];
            int[] y = new int[1];
            int[] w = new int[1];
            int[] h = new int[1];
            GLFW.glfwGetWindowPos(window, x, y);
            GLFW.glfwGetWindowSize(window, w, h);
            boolean same = x[0] == bx && y[0] == by && w[0] == bw && h[0] == bh;
            if (!same) {
                // Spieler hat das Vollbild verlassen -> Rahmen wiederherstellen.
                GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_TRUE);
                borderless = false;
            }
        }
    }
}
