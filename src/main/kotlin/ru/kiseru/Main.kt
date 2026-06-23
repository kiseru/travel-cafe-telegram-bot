package ru.kiseru

import com.github.kotlintelegrambot.bot
import com.github.kotlintelegrambot.dispatch
import com.github.kotlintelegrambot.dispatcher.command
import com.github.kotlintelegrambot.dispatcher.handlers.MessageHandlerEnvironment
import com.github.kotlintelegrambot.dispatcher.message
import com.github.kotlintelegrambot.entities.ChatId
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Модель места, которое сохраняет пользователь.
 *
 * @property city Город, в котором находится место.
 * @property name Название заведения (кафе, ресторан и т.д.).
 * @property link Ссылка на местоположение (например, Yandex Maps).
 */
data class Place(
    val city: String,
    val name: String,
    val link: String,
)

/**
 * Хранилище всех добавленных мест в памяти.
 */
private val places = CopyOnWriteArrayList<Place>()

/**
 * Хранилище состояний пользователей.
 * Ключ — идентификатор чата, значение — текущее состояние пользователя.
 */
private val userStates = ConcurrentHashMap<Long, UserState>()

/**
 * Состояния пользователя в диалоге с ботом.
 */
enum class UserState {
    /** Пользователь без активного диалога — сообщения игнорируются. */
    IDLE,

    /** Бот ожидает от пользователя сообщение с данными нового места (город, название, ссылка). */
    WAITING_ADDING_LOCATION,
}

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
                        
                        Доступные команды:
                        /add_place — добавить новое место
                    """.trimIndent()
                )
                userStates[message.chat.id] = UserState.IDLE
            }

            command("add_place") {
                bot.sendMessage(
                    chatId = ChatId.fromId(message.chat.id),
                    text = """
                        Отправь одним сообщением информацию о месте в формате:
                        
                        Город
                        Название места
                        Ссылка на местоположение
                        
                        Пример:
                        Москва
                        Кофейня "Уголок"
                        https://yandex.ru/maps/org/...
                    """.trimIndent()
                )
                userStates[message.chat.id] = UserState.WAITING_ADDING_LOCATION
            }

            message {
                if (message.text?.startsWith('/') == true) return@message

                val state = userStates[message.chat.id] ?: return@message

                when (state) {
                    UserState.IDLE -> return@message
                    UserState.WAITING_ADDING_LOCATION -> {
                        userStates[message.chat.id] = UserState.IDLE
                        handleAddingLocation()
                    }
                }
            }
        }
    }

    bot.startPolling()
}

/**
 * Обрабатывает сообщение пользователя в режиме добавления места.
 *
 * Ожидает текст из трёх строк: город, название места и ссылка на местоположение.
 * При успешном парсинге сохраняет место в [places] и отправляет подтверждение.
 * При неверном формате отправляет сообщение об ошибке.
 */
private fun MessageHandlerEnvironment.handleAddingLocation() {
    val text = message.text ?: return
    val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }

    if (lines.size != 3) {
        bot.sendMessage(
            chatId = ChatId.fromId(message.chat.id),
            text = "Ожидается ровно 3 строки: Город, Название, Ссылка. Попробуй ещё раз через /add"
        )
        return
    }

    val place = Place(city = lines[0], name = lines[1], link = lines[2])
    places.add(place)

    bot.sendMessage(
        chatId = ChatId.fromId(message.chat.id),
        text = """
            Место сохранено! ✅
            
            Город: ${place.city}
            Название: ${place.name}
            Ссылка: ${place.link}
            
            Всего сохранено мест: ${places.size}
        """.trimIndent()
    )
}