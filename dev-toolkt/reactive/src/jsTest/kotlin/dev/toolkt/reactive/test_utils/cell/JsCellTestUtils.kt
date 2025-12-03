package dev.toolkt.reactive.test_utils.cell

import dev.toolkt.platform.PlatformWeakReference
import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.test_utils.JsGarbageCollectorUtils.awaitCollection

internal object JsCellTestUtils {
    suspend fun <ValueT> ensureCollectible(
        buildCell: () -> Cell<ValueT>,
    ) {
        val (subjectCellWeakRef, subjectVertexWeakRef) = run {
            val subjectCell = buildCell()

            Pair(
                PlatformWeakReference(subjectCell), PlatformWeakReference(subjectCell.getVertex())
            )
        }

        subjectCellWeakRef.awaitCollection()

        subjectVertexWeakRef.awaitCollection()
    }
}
