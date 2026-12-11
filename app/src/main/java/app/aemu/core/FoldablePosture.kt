package app.aemu.core

/**
 * Foldable screen posture. The guest Android sees a single display: posture is a
 * host-side simulation of how the app frames that display (and draws the hinge),
 * so it can be changed while the VM is running, without a reboot or a new config.
 */
enum class FoldablePosture(val id: Int) {
    FLAT(0),
    FLEX(1),
    CLOSED(2);

    companion object {
        fun fromId(id: Int) = entries.firstOrNull { it.id == id } ?: FLAT
    }
}