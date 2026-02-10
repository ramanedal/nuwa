package com.nuwa.mesh.data.mesh

import java.util.PriorityQueue

object MeshOutbox {

    private val queue = PriorityQueue<MeshPacket> { a, b ->
        b.priority.ordinal - a.priority.ordinal
    }

    fun enqueue(packet: MeshPacket) {
        synchronized(queue) {
            queue.add(packet)
        }
    }

    fun next(): MeshPacket? {
        return synchronized(queue) {
            queue.poll()
        }
    }
    
    fun isEmpty(): Boolean = synchronized(queue) { queue.isEmpty() }
}
