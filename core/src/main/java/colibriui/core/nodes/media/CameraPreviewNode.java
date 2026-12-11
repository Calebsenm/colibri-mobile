package colibriui.core.nodes.media;

import java.util.Objects;

import colibriui.core.Component;
import colibriui.core.State;

/**
 * Vista previa de camara en vivo (Camera2). Control declarativo por State:
 * front (true=frontal), flash (true=antorcha), captureSignal (incrementar
 * dispara foto) y photoPath (ruta del JPEG capturado).
 * faceDetect=true superpone rectangulos sobre rostros detectados (API Camera2).
 */
public record CameraPreviewNode(State<Boolean> front, State<Boolean> flash,
                                State<Integer> captureSignal, State<String> photoPath,
                                boolean faceDetect) implements Component {
    public CameraPreviewNode {
        Objects.requireNonNull(front, "front");
        Objects.requireNonNull(flash, "flash");
        Objects.requireNonNull(captureSignal, "captureSignal");
        Objects.requireNonNull(photoPath, "photoPath");
    }
}
