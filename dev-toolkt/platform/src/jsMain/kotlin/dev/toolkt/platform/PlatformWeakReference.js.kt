package dev.toolkt.platform

import dev.toolkt.js.WeakRef

actual class PlatformWeakReference<T : Any> actual constructor(value: T) {
    private val weakRef = WeakRef(value)

    actual fun get(): T? = weakRef.deref()
}
