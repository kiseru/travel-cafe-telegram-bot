package ru.kiseru

import com.github.kotlintelegrambot.bot
import com.github.kotlintelegrambot.dispatch
import com.github.kotlintelegrambot.dispatcher.command
import com.github.kotlintelegrambot.entities.ChatId

fun main() {
    val bot = bot {
        token = System.getenv("BOT_TOKEN") ?: throw IllegalStateException("Переменная окружения BOT_TOKEN не задана")
        dispatch {
            command("start") {
                bot.sendMessage(
                    chatId = ChatId.fromId(message.chat.id),
                    text = """
                        Добро пожаловать в Travel Cafe! ☕️🗺️
                        
                        Я помогу сохранять информацию о кафе, ресторанах и других интересных местах, а также находить их по поиску.
                    """.trimIndent()
                )
            }
        }
    }

    bot.startPolling()
}