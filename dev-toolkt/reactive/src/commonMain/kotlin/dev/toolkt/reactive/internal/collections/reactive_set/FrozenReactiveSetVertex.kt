package dev.toolkt.reactive.internal.collections.reactive_set

interface FrozenReactiveSetVertex<out ElementT> : ReactiveSetVertex<ElementT> {
    override val ongoingChange: Nothing?
}
