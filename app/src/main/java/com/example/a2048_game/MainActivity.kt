package com.example.a2048_game

import android.graphics.Color
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var gridLayout: GridLayout
    private val size = 4
    private val board = Array(size) { IntArray(size) }
    private val cells = Array(size) { arrayOfNulls<TextView>(size) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gridLayout = findViewById(R.id.grid)

        createCells()
        addRandom()
        addRandom()
        updateUI()

        val gesture = GestureDetector(this, SwipeListener())
        gridLayout.setOnTouchListener { _, e -> gesture.onTouchEvent(e) }
    }

    private fun createCells() {

        val screenWidth = resources.displayMetrics.widthPixels
        val cellSize = screenWidth / 4 - 40

        for (r in 0 until size) {
            for (c in 0 until size) {

                val tv = TextView(this)
                tv.textSize = 24f
                tv.setBackgroundColor(Color.LTGRAY)
                tv.setTextColor(Color.BLACK)
                tv.gravity = android.view.Gravity.CENTER

                val params = GridLayout.LayoutParams()
                params.width = cellSize
                params.height = cellSize
                params.setMargins(8,8,8,8)

                tv.layoutParams = params

                cells[r][c] = tv
                gridLayout.addView(tv)
            }
        }
    }

    private fun addRandom() {
        val empty = mutableListOf<Pair<Int,Int>>()

        for (r in 0 until size)
            for (c in 0 until size)
                if (board[r][c] == 0) empty.add(r to c)

        if (empty.isNotEmpty()) {
            val (r,c) = empty.random()
            board[r][c] = if (Random.nextInt(10)==0) 4 else 2
        }
    }

    private fun updateUI() {
        for (r in 0 until size) {
            for (c in 0 until size) {
                val v = board[r][c]
                val cell = cells[r][c]!!
                cell.text = if (v==0) "" else v.toString()
                cell.setBackgroundColor(getColorFor(v))
            }
        }
    }

    private fun getColorFor(v:Int):Int {
        return when(v){
            0 -> Color.LTGRAY
            2 -> Color.parseColor("#EEE4DA")
            4 -> Color.parseColor("#EDE0C8")
            8 -> Color.parseColor("#F2B179")
            16 -> Color.parseColor("#F59563")
            32 -> Color.parseColor("#F67C5F")
            64 -> Color.parseColor("#F65E3B")
            else -> Color.parseColor("#EDCF72")
        }
    }

    private fun moveLeft() {
        for (r in 0 until size) {
            val row = board[r].filter { it!=0 }.toMutableList()

            var i=0
            while (i<row.size-1){
                if (row[i]==row[i+1]){
                    row[i]*=2
                    row.removeAt(i+1)
                }
                i++
            }

            while (row.size<size) row.add(0)
            board[r] = row.toIntArray()
        }
    }

    private fun rotate() {
        val new = Array(size){IntArray(size)}
        for (r in 0 until size)
            for (c in 0 until size)
                new[c][size-1-r] = board[r][c]

        for (r in 0 until size)
            board[r] = new[r]
    }

    private fun move(dir:Int){
        repeat(dir) { rotate() }
        moveLeft()
        repeat((4-dir)%4) { rotate() }

        addRandom()
        updateUI()
    }
    inner class SwipeListener: GestureDetector.SimpleOnGestureListener() {

        private val th = 100

        override fun onDown(e: MotionEvent): Boolean {
            return true
        }

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            vx: Float,
            vy: Float
        ): Boolean {

            if (e1 == null) return false

            val dx = e2.x - e1.x
            val dy = e2.y - e1.y

            if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                if (dx > th) move(2)
                else if (dx < -th) move(0)
            } else {
                if (dy > th) move(3)
                else if (dy < -th) move(1)
            }

            return true
        }
    }

}
