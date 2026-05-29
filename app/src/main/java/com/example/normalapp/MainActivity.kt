package com.example.normalapp

import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private val reentrantLock = ReentrantLock()
    private val objectLock = java.lang.Object()
    
    private var counter = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnReentrantLock = findViewById<Button>(R.id.btnReentrantLock)
        val btnObjectLock = findViewById<Button>(R.id.btnObjectLock)

        btnReentrantLock.setOnClickListener {
            runReentrantLockLogic()
        }

        btnObjectLock.setOnClickListener {
            runObjectLockLogic()
        }
        
        // Start background worker to occasionally hold locks to simulate real-world contention
        startBackgroundWorkers()
    }

    private fun runReentrantLockLogic() {
        Log.d("NormalApp", "Attempting to acquire ReentrantLock on Main Thread")
        reentrantLock.lock()
        try {
            Log.d("NormalApp", "Acquired ReentrantLock on Main Thread")
            counter++
            // Simulate brief normal work
            Thread.sleep(10)
        } finally {
            reentrantLock.unlock()
            Log.d("NormalApp", "Released ReentrantLock on Main Thread")
        }
    }

    private fun runObjectLockLogic() {
        Log.d("NormalApp", "Attempting to acquire Object Lock on Main Thread")
        synchronized(objectLock) {
            Log.d("NormalApp", "Acquired Object Lock on Main Thread")
            counter++
            // Simulate brief normal work
            Thread.sleep(10)
            Log.d("NormalApp", "Released Object Lock on Main Thread")
        }
    }

    private fun startBackgroundWorkers() {
        thread(start = true, name = "ReentrantLock-Worker") {
            while (!isDestroyed) {
                reentrantLock.lock()
                try {
                    // Normal brief work in background
                    Thread.sleep(20)
                } catch (e: InterruptedException) {
                    break
                } finally {
                    reentrantLock.unlock()
                }
                Thread.sleep(100)
            }
        }

        thread(start = true, name = "ObjectLock-Worker") {
            while (!isDestroyed) {
                synchronized(objectLock) {
                    try {
                        // Normal brief work in background
                        Thread.sleep(20)
                    } catch (e: InterruptedException) {
                        // ignore
                    }
                }
                Thread.sleep(100)
            }
        }
    }
}