package dev.toolkt.js

external class WeakRef<T>(value: T) {
    fun deref(): T?
}
