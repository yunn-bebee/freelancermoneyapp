package com.example.freelancermoneyapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

fun <T> LiveData<T>.getOrAwaitValue(
    time: Long = 2,
    timeUnit: TimeUnit = TimeUnit.SECONDS
): T {
    var data: T? = null
    val latch = CountDownLatch(1)
    val observer = object : Observer<T> {
        override fun onChanged(value: T) {
            data = value
            latch.countDown()
            removeObserver(this)
        }
    }
    observeForever(observer)
    try {
        if (!latch.await(time, timeUnit)) {
            throw TimeoutException("LiveData value was never set.")
        }
    } finally {
        removeObserver(observer)
    }
    @Suppress("UNCHECKED_CAST")
    return data as T
}

/**
 * Observes the LiveData and returns the last value emitted during the (synchronous)
 * observation. Use this for MediatorLiveData, which may emit an intermediate value
 * before all of its sources have been applied.
 */
fun <T> LiveData<T>.getLatestValue(): T {
    var data: T? = null
    val observer = Observer<T> { data = it }
    observeForever(observer)
    removeObserver(observer)
    @Suppress("UNCHECKED_CAST")
    return data as T
}
