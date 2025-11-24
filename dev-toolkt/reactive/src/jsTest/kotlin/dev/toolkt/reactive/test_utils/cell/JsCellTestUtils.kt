package dev.toolkt.reactive.test_utils.cell

import dev.toolkt.platform.PlatformWeakReference
import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.test_utils.JsGarbageCollectionUtils.awaitCollection

internal object JsCellTestUtils {
    suspend fun <ValueT> ensureCollectible(
        buildCell: () -> Cell<ValueT>,
    ) {
        val (subjectCellWeakRef, subjectCellVertexWeakRef) = run {
            val subjectCell = buildCell()

            Pair(
                PlatformWeakReference(subjectCell), PlatformWeakReference(subjectCell.vertex)
            )
        }

        subjectCellWeakRef.awaitCollection()

        subjectCellVertexWeakRef.awaitCollection()
    }
}
