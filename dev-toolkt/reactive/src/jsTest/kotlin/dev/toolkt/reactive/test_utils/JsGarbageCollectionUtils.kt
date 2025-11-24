package dev.toolkt.reactive.test_utils

import dev.toolkt.js.FinalizationRegistry
import dev.toolkt.platform.PlatformWeakReference
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object JsGarbageCollectionUtils {
    private val finalizationRegistry =
        FinalizationRegistry<CancellableContinuation<Unit>, CancellableContinuation<Unit>> { continuation ->
            continuation.resume(Unit)
        }

    suspend fun <T : Any> PlatformWeakReference<T>.awaitCollection() {
        suspendCancellableCoroutine { continuation ->
            when (val target = get()) {
                null -> {
                    continuation.resume(Unit)
                }

                else -> {
                    finalizationRegistry.register(
                        target = target,
                        heldValue = continuation,
                        unregisterToken = continuation,
                    )

                    continuation.invokeOnCancellation {
                        finalizationRegistry.unregister(
                            unregisterToken = continuation,
                        )
                    }
                }
            }
        }
    }
}
