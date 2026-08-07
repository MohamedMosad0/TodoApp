package com.mohamedmosad.todoapp.ui.screens.main.fragments.todo_list

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.mohamedmosad.todoapp.R

class SwipeToDeleteCallback(
    context: Context,
    private val onDeleteSwiped: (position: Int) -> Unit
) : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.red)
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 14f * context.resources.displayMetrics.density
        textAlign = Paint.Align.CENTER
    }

    private val deleteIcon: Drawable? = ContextCompat.getDrawable(context, R.drawable.ic_delete)
    private val cornerRadius = 16f * context.resources.displayMetrics.density

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean = false

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        val position = viewHolder.bindingAdapterPosition
        if (position != RecyclerView.NO_POSITION) {
            onDeleteSwiped(position)
        }
    }

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        val itemView = viewHolder.itemView

        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && dX > 0) {
            val backgroundRect = RectF(
                itemView.left.toFloat(),
                itemView.top.toFloat(),
                itemView.left.toFloat() + dX,
                itemView.bottom.toFloat()
            )
            c.drawRoundRect(backgroundRect, cornerRadius, cornerRadius, backgroundPaint)

            deleteIcon?.let { icon ->
                val iconWidth = icon.intrinsicWidth.takeIf { it > 0 } ?: (28 * recyclerView.context.resources.displayMetrics.density).toInt()
                val iconHeight = icon.intrinsicHeight.takeIf { it > 0 } ?: (28 * recyclerView.context.resources.displayMetrics.density).toInt()

                val centerX = (itemView.left.toFloat() + dX / 2f).coerceAtMost(itemView.left.toFloat() + 60f * recyclerView.context.resources.displayMetrics.density)
                val centerY = itemView.top + (itemView.height / 2f) - (10f * recyclerView.context.resources.displayMetrics.density)

                if (dX > iconWidth / 2f) {
                    val iconLeft = (centerX - iconWidth / 2f).toInt()
                    val iconTop = (centerY - iconHeight / 2f).toInt()
                    val iconRight = iconLeft + iconWidth
                    val iconBottom = iconTop + iconHeight

                    icon.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                    icon.draw(c)

                    val textY = iconBottom + (16f * recyclerView.context.resources.displayMetrics.density)
                    c.drawText(recyclerView.context.getString(R.string.delete), centerX, textY, textPaint)
                }
            }
        }

        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }
}
