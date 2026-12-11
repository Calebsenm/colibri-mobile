package colibriui.widgets;

import java.util.Objects;

/** Un paso de Timeline: titulo, tiempo y estado. No es un Component (lo compone UI.Timeline). */
public record Step(String title, String time, StepState state) {
    public Step {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(time, "time");
        Objects.requireNonNull(state, "state");
    }
}
