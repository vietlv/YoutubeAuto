package com.autotube.car

import android.content.Intent
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template

class AutoTubeMainScreen(carContext: CarContext) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val listBuilder = ItemList.Builder()

        val presets = listOf(
            "Nhạc Lofi thư giãn lái xe" to "Phát nhạc Lofi Chill",
            "Tin tức thời sự hôm nay" to "Mở bản tin nhanh",
            "Podcast công nghệ & xe" to "Nghe Podcast",
            "Mở trình phát AutoTube đầy đủ" to "Chạm để mở WebView trên thiết bị"
        )

        presets.forEach { (title, subtitle) ->
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(title)
                    .addText(subtitle)
                    .setOnClickListener {
                        val intent = Intent(carContext, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            putExtra("voice_query", title)
                        }
                        carContext.startActivity(intent)
                    }
                    .build()
            )
        }

        return ListTemplate.Builder()
            .setSingleList(listBuilder.build())
            .setTitle("AutoTube — Android Auto")
            .setHeaderAction(Action.APP_ICON)
            .build()
    }
}
