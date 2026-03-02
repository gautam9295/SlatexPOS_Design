package com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas

import android.content.Context
import android.view.DragEvent
import android.widget.FrameLayout
import com.google.gson.Gson
import com.slatex.pos.domain.dto.response.sync.TableList

class DragDropHostView(
    context: Context
) : FrameLayout(context) {

    var onDrop: ((TableList, Int, Int) -> Unit)? = null

    init {
        setOnDragListener { _, event ->
            if (event.action == DragEvent.ACTION_DROP) {

                val json = event.clipData
                    .getItemAt(0).text.toString()

                val table = Gson().fromJson(json, TableList::class.java)

                onDrop?.invoke(
                    table,
                    event.x.toInt(),
                    event.y.toInt()
                )
                true
            } else true
        }
    }
}
