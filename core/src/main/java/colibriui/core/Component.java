package colibriui.core;

import java.util.List;

import colibriui.core.nodes.AnimKind;
import colibriui.core.nodes.ContentDescriptionNode;
import colibriui.core.nodes.AnimNode;
import colibriui.core.nodes.AnimatedCrossfadeNode;
import colibriui.core.nodes.AnimatedVisibilityNode;
import colibriui.core.nodes.ClickableNode;
import colibriui.core.nodes.DisabledNode;
import colibriui.core.nodes.LongPressNode;
import colibriui.core.nodes.RippleNode;
import colibriui.core.nodes.StyledNode;
import colibriui.core.nodes.buttons.ChipNode;
import colibriui.core.nodes.buttons.DangerButtonNode;
import colibriui.core.nodes.buttons.FabNode;
import colibriui.core.nodes.buttons.GhostButtonNode;
import colibriui.core.nodes.buttons.FabExtendedNode;
import colibriui.core.nodes.buttons.IconButtonNode;
import colibriui.core.nodes.buttons.PillNode;
import colibriui.core.nodes.buttons.PrimaryButtonNode;
import colibriui.core.nodes.buttons.SuccessButtonNode;
import colibriui.core.nodes.buttons.TrendNode;
import colibriui.core.nodes.containers.AccordionNode;
import colibriui.core.nodes.containers.BottomSheetNode;
import colibriui.core.nodes.containers.AvatarNode;
import colibriui.core.nodes.containers.BadgeNode;
import colibriui.core.nodes.containers.BreadcrumbNode;
import colibriui.core.nodes.containers.CardNode;
import colibriui.core.nodes.containers.DrawerHeaderNode;
import colibriui.core.nodes.containers.DrawerNode;
import colibriui.core.nodes.containers.EmptyStateNode;
import colibriui.core.nodes.containers.ErrorStateNode;
import colibriui.core.nodes.containers.GradientCardNode;
import colibriui.core.nodes.containers.GridNode;
import colibriui.core.nodes.containers.HeaderNode;
import colibriui.core.nodes.containers.HeroNode;
import colibriui.core.nodes.containers.ItemNode;
import colibriui.core.nodes.containers.LazyListNode;
import colibriui.core.nodes.containers.ListNode;
import colibriui.core.nodes.containers.ScreenNode;
import colibriui.core.nodes.containers.ScrollHorizontalNode;
import colibriui.core.nodes.containers.ScrollNode;
import colibriui.core.nodes.containers.SectionNode;
import colibriui.core.nodes.containers.SegmentedNode;
import colibriui.core.nodes.containers.StatusDotNode;
import colibriui.core.nodes.containers.TabsNode;
import colibriui.core.nodes.feedback.BarChartNode;
import colibriui.core.nodes.feedback.CompassNode;
import colibriui.core.nodes.feedback.DialogNode;
import colibriui.core.nodes.feedback.LoadingNode;
import colibriui.core.nodes.feedback.LoadingOverlayNode;
import colibriui.core.nodes.feedback.ProgressBarNode;
import colibriui.core.nodes.feedback.ParticlesNode;
import colibriui.core.nodes.feedback.PieChartNode;
import colibriui.core.nodes.feedback.ProgressRingNode;
import colibriui.core.nodes.feedback.RollingCounterNode;
import colibriui.core.nodes.feedback.PullToRefreshNode;
import colibriui.core.nodes.feedback.RatingInputNode;
import colibriui.core.nodes.feedback.RatingNode;
import colibriui.core.nodes.feedback.SkeletonNode;
import colibriui.core.nodes.feedback.SparklineNode;
import colibriui.core.nodes.feedback.WaveformNode;
import colibriui.core.nodes.input.CheckNode;
import colibriui.core.nodes.input.DatePickerNode;
import colibriui.core.nodes.input.DropdownNode;
import colibriui.core.nodes.input.FieldIconNode;
import colibriui.core.nodes.input.FieldNode;
import colibriui.core.nodes.input.FieldNumberNode;
import colibriui.core.nodes.input.FieldOTPNode;
import colibriui.core.nodes.input.PasswordNode;
import colibriui.core.nodes.input.RadioNode;
import colibriui.core.nodes.input.SearchBarNode;
import colibriui.core.nodes.input.SliderNode;
import colibriui.core.nodes.input.TextAreaNode;
import colibriui.core.nodes.input.TimePickerNode;
import colibriui.core.nodes.input.ToggleNode;
import colibriui.core.nodes.layout.AlignNode;
import colibriui.core.nodes.layout.CenterNode;
import colibriui.core.nodes.layout.ColumnNode;
import colibriui.core.nodes.layout.DividerNode;
import colibriui.core.nodes.layout.ExpandedNode;
import colibriui.core.nodes.layout.GapNode;
import colibriui.core.nodes.layout.PositionedNode;
import colibriui.core.nodes.layout.RowNode;
import colibriui.core.nodes.layout.SpacerNode;
import colibriui.core.nodes.layout.StackNode;
import colibriui.core.nodes.layout.WrapNode;
import colibriui.core.nodes.media.CameraPreviewNode;
import colibriui.core.nodes.media.IconInCircleNode;
import colibriui.core.nodes.media.MapNode;
import colibriui.core.nodes.media.IconNode;
import colibriui.core.nodes.media.ImageNode;
import colibriui.core.nodes.media.ImageRoundedNode;
import colibriui.core.nodes.media.SvgNode;
import colibriui.core.nodes.media.VideoNode;
import colibriui.core.nodes.media.VideoThumbnailNode;
import colibriui.core.nodes.text.BodyNode;
import colibriui.core.nodes.text.CaptionNode;
import colibriui.core.nodes.text.DisplayNode;
import colibriui.core.nodes.text.HeadingNode;
import colibriui.core.nodes.text.LabelNode;
import colibriui.core.nodes.text.SubheadingNode;

/**
 * Todo elemento de la UI es un Component.
 *
 * <p>La jerarquia es cerrada (sealed) -&gt; el renderizador es exhaustivo y el
 * compilador obliga a manejar cada tipo nuevo de nodo en el switch del renderer.
 *
 * <p>Nota de capas: este modulo NO depende del modulo theme, por eso
 * {@link #padding(double)} construye el estilo directamente con {@link Style}
 * y no con {@code StyleBuilders} (que vive en theme).
 */
public sealed interface Component permits
    // Wrappers y animacion
    StyledNode, ClickableNode, LongPressNode, DisabledNode, AnimNode, RippleNode, AnimatedVisibilityNode, AnimatedCrossfadeNode,
    ContentDescriptionNode,

    // Layout
    ColumnNode, RowNode, StackNode, WrapNode, CenterNode, ExpandedNode, GapNode, DividerNode, SpacerNode,
    AlignNode, PositionedNode,

    // Texto
    DisplayNode, HeadingNode, SubheadingNode, BodyNode, CaptionNode, LabelNode,

    // Botones
    PrimaryButtonNode, DangerButtonNode, SuccessButtonNode, GhostButtonNode,
    IconButtonNode, FabNode, ChipNode, PillNode, TrendNode, FabExtendedNode,

    // Contenedores
    ScreenNode, HeaderNode, CardNode, ItemNode, ListNode, LazyListNode, GridNode, ScrollNode, ScrollHorizontalNode,
    SectionNode, BadgeNode, AvatarNode, TabsNode, DrawerNode, EmptyStateNode,
    StatusDotNode, GradientCardNode, HeroNode, ErrorStateNode, DrawerHeaderNode,
    BreadcrumbNode, SegmentedNode, AccordionNode, BottomSheetNode,

    // Input
    FieldNode, PasswordNode, FieldNumberNode, TextAreaNode, CheckNode, ToggleNode, SliderNode,
    RadioNode, DropdownNode, DatePickerNode, TimePickerNode, SearchBarNode,
    FieldIconNode, FieldOTPNode,

    // Media
    ImageNode, IconNode, SvgNode, VideoNode, IconInCircleNode, ImageRoundedNode, VideoThumbnailNode,
    CameraPreviewNode, MapNode,

    // Feedback declarativo
    LoadingNode, ProgressBarNode, PullToRefreshNode, ProgressRingNode, RatingNode,
    RatingInputNode, SparklineNode, SkeletonNode, LoadingOverlayNode,
    WaveformNode, ParticlesNode, BarChartNode, PieChartNode, RollingCounterNode, CompassNode,
    DialogNode
{
    /** Aplica un estilo (se envuelve en StyledNode). */
    default Component style(Style style) {
        return new StyledNode(this, style);
    }

    /** Atajo: padding uniforme en todos los lados. */
    default Component padding(double all) {
        return style(Style.empty().pad(all));
    }

    /** Atajo: padding horizontal (h) y vertical (v). */
    default Component padding(double h, double v) {
        return style(Style.empty().pad(h, v));
    }

    /** Atajo: margen uniforme en todos los lados. */
    default Component margin(double all) {
        return style(Style.empty().margin(all));
    }

    /** Etiqueta de accesibilidad para lectores de pantalla. */
    default Component contentDescription(String label) {
        return new ContentDescriptionNode(this, label);
    }

    /** Accion al pulsar cualquier componente (ClickableNode). */
    default Component onClick(Runnable action) {
        return new ClickableNode(this, action);
    }

    /** Accion al mantener pulsado cualquier componente (LongPressNode). */
    default Component longPress(Runnable action) {
        return new LongPressNode(this, action);
    }

    /** Deshabilita este componente y su subarbol (atenuado y sin interaccion). */
    default Component disabled() { return new DisabledNode(this, true); }

    /** Habilita/deshabilita este componente y su subarbol. */
    default Component disabled(boolean disabled) { return new DisabledNode(this, disabled); }

    // ---------- micro-animaciones (modificadores universales) ----------

    /** Aparecer con fade suave (300ms por defecto). */
    default Component fadeIn() { return fadeIn(300); }
    default Component fadeIn(long durationMs) { return new AnimNode(this, AnimKind.FADE, durationMs); }

    /** Entrar deslizando desde abajo (300ms). */
    default Component slideUp() { return new AnimNode(this, AnimKind.SLIDE_UP, 300); }

    /** Escalar desde pequeno hasta el tamano final (300ms). */
    default Component scaleIn() { return new AnimNode(this, AnimKind.SCALE_IN, 300); }

    /** Efecto de pulsacion: escala 0.97 al mantener pulsado (150ms, ease-out). */
    default Component press() { return new AnimNode(this, AnimKind.PRESS, 150); }

    /** Pulso de opacidad en bucle (placeholders mientras carga). */
    default Component shimmer() { return new AnimNode(this, AnimKind.SHIMMER, 900); }

    /** Ripple de material al pulsar, con el color dado (nullable = primario del sistema). */
    default Component ripple(Color color) { return new RippleNode(this, color); }

    /** Helper para los records contenedores: copia defensiva e inmutable de hijos. */
    static List<Component> copyOfChildren(List<Component> children) {
        return List.copyOf(children);
    }
}
