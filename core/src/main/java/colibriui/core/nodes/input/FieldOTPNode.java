package colibriui.core.nodes.input;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/** Codigo OTP de N casillas (una por digito), enlazado a State<String>. */
public record FieldOTPNode(int length, State<String> state) implements Component {
    public FieldOTPNode {
        Objects.requireNonNull(state, "state");
        if (length < 1) throw new IllegalArgumentException("length debe ser >= 1");
    }
}
