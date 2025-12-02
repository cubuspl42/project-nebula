package dev.toolkt.reactive.internal.collections

data class TaggedEntry<out ElementT> internal constructor(
    val tag: Any?,
    val element: ElementT,
) {
    companion object {
        fun <ElementT> ofSetElement(
            element: ElementT,
        ): TaggedEntry<ElementT> = TaggedEntry(
            tag = element,
            element = element,
        )
    }

    fun <TransformedElementT> map(
        transform: (ElementT) -> TransformedElementT,
    ): TaggedEntry<TransformedElementT> = TaggedEntry(
        tag = tag,
        element = transform(element),
    )
}
