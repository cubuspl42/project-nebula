package dev.toolkt.reactive.collections

import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex

interface ReactiveBag<out ElementT> : ReactiveCollection<ElementT> {
    class Ordinary<out ElementT> internal constructor(
        override val vertex: ReactiveBagVertex<ElementT>,
    ) : ReactiveBag<ElementT>

    override val vertex: ReactiveBagVertex<ElementT>
}
