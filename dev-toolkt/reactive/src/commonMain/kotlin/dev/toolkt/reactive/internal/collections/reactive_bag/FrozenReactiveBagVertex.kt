package dev.toolkt.reactive.internal.collections.reactive_bag

interface FrozenReactiveBagVertex<out ElementT> : ReactiveBagVertex<ElementT> {
    override val ongoingBagChange: Nothing?
}
