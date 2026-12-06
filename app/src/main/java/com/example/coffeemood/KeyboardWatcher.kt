package com.example.coffeemood

import android.graphics.Rect
import android.view.View
import android.view.ViewTreeObserver

// Следит за клавиатурой: onChange(true), когда она появилась, и onChange(false), когда скрылась
class KeyboardWatcher(
    private val rootView: View,
    private val onChange: (isOpen: Boolean) -> Unit
) {
    private var isOpen = false

    private val listener = ViewTreeObserver.OnGlobalLayoutListener {
        val visibleFrame = Rect()
        rootView.getWindowVisibleDisplayFrame(visibleFrame)
        val screenHeight = rootView.rootView.height
        val hiddenHeight = screenHeight - visibleFrame.bottom

        // Если закрыто больше 15 % высоты экрана, значит, это клавиатура
        val nowOpen = hiddenHeight > screenHeight * 0.15
        if (nowOpen != isOpen) {
            isOpen = nowOpen
            onChange(nowOpen)
        }
    }

    fun start() {
        rootView.viewTreeObserver.addOnGlobalLayoutListener(listener)
    }

    fun stop() {
        if (rootView.viewTreeObserver.isAlive) {
            rootView.viewTreeObserver.removeOnGlobalLayoutListener(listener)
        }
    }
}