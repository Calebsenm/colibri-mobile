/**
 * Modulo del nucleo. Necesario para que la jerarquia sealed de
 * {@code colibriui.core.Component} pueda declarar subtipos permitidos
 * en subpaquetes (nodes.layout, nodes.text, ...): en el modulo
 * innominado (classpath) Java exige que esten en el mismo paquete.
 *
 * <p>En tiempo de ejecucion Android el jar se usa en classpath como
 * cualquier otra libreria; module-info no estorba a d8.
 */
module colibriui.core {
    exports colibriui.core;
    exports colibriui.core.net;
    exports colibriui.core.nodes;
    exports colibriui.core.nodes.layout;
    exports colibriui.core.nodes.text;
    exports colibriui.core.nodes.buttons;
    exports colibriui.core.nodes.containers;
    exports colibriui.core.nodes.input;
    exports colibriui.core.nodes.media;
    exports colibriui.core.nodes.feedback;
}
