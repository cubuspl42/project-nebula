package org.example

import dev.toolkt.collections.data_structures.binary_tree.MutableBalancedBinaryTree

class App {
    val greeting: String = "Hello World!"
}

fun main() {
    val mutableBalancedBinaryTree = MutableBalancedBinaryTree.createRedBlack<Int>()

    println(App().greeting)
}
