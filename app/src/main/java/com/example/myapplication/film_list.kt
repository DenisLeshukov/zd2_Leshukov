package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.lifecycleScope
import com.squareup.picasso.Picasso
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import android.graphics.*
import android.util.DisplayMetrics
import androidx.core.content.ContextCompat
import com.squareup.picasso.Transformation

class film_list : AppCompatActivity() {

    private lateinit var Lucifer: ImageView
    private lateinit var The_Witcher: ImageView
    private lateinit var Lost: ImageView
    private lateinit var The_Magicans: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_film_list)


        Lucifer = findViewById(R.id.Lucifer)
        The_Witcher = findViewById(R.id.The_Witcher)
        Lost = findViewById(R.id.Lost)
        The_Magicans = findViewById(R.id.The_Magicans)

        lifecycleScope.launch {
            loadMoviePosterSequentially()
        }


    }

    private suspend fun loadMoviePosterSequentially() {
        loadMoviePoster("Lucifer", Lucifer)
        loadMoviePoster("The Witcher", The_Witcher)
        loadMoviePoster("Lost", Lost)
        loadMoviePoster("The Magicians", The_Magicans)
    }

    private suspend fun loadMoviePoster(title: String, imageView: ImageView) {
        lifecycleScope.launch {
            try {
                val movieData = withContext(Dispatchers.IO) {
                    getMovieData(title)
                }

                val jsonObject = JSONObject(movieData)

                if (jsonObject.has("Error")) {
                    throw Exception(jsonObject.getString("Error"))
                }

                val posterUrl = jsonObject.getString("Poster")
                val movieTitle = jsonObject.getString("Title")

                withContext(Dispatchers.Main) {
                    if (posterUrl != "N/A" && posterUrl.isNotEmpty()) {
                        Picasso.get()
                            .load(posterUrl)
                            .transform(MoviePosterTransformation(movieTitle))
                            .placeholder(createPlaceholderWithText(movieTitle, imageView.context))
                            .error(createErrorWithText(movieTitle, imageView.context))
                            .into(imageView)
                    } else {
                        // Для изображений без постера
                        imageView.setImageDrawable(
                            createPlaceholderWithText(movieTitle, imageView.context)
                        )
                    }
                }

            } catch (e: Exception) {
                Log.e("MoviesScreen", "Ошибка загрузки: $title", e)
                withContext(Dispatchers.Main) {
                    imageView.setImageDrawable(
                        createErrorWithText(title, imageView.context)
                    )
                }
            }
        }
    }

    class MoviePosterTransformation(
        private val title: String,
        private val showTriangle: Boolean = true
    ) : Transformation {

        override fun transform(source: Bitmap): Bitmap {
            val result = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(result)

            // 1. Рисуем оригинальное изображение
            canvas.drawBitmap(source, 0f, 0f, null)

            // 2. Добавляем градиентный оверлей сверху и снизу для читаемости текста
            val gradientPaint = Paint()
            val gradient = LinearGradient(
                0f, 0f, 0f, source.height.toFloat(),
                intArrayOf(
                    Color.argb(180, 0, 0, 0),    // Темный сверху
                    Color.TRANSPARENT,            // Прозрачный в центре
                    Color.argb(180, 0, 0, 0)      // Темный снизу
                ),
                floatArrayOf(0f, 0.3f, 1f),
                Shader.TileMode.CLAMP
            )
            gradientPaint.shader = gradient
            canvas.drawRect(0f, 0f, source.width.toFloat(), source.height.toFloat(), gradientPaint)

            // 3. Рисуем белый треугольник по центру (иконка play)
            if (showTriangle) {
                drawPlayTriangle(canvas, source.width, source.height)
            }

            // 4. Добавляем название фильма внизу
            drawMovieTitle(canvas, title, source.width, source.height)

            // 5. Добавляем тонкую рамку вокруг изображения
            val borderPaint = Paint().apply {
                color = Color.argb(150, 255, 255, 255)
                style = Paint.Style.STROKE
                strokeWidth = 2f
                isAntiAlias = true
            }
            canvas.drawRect(1f, 1f, source.width - 1f, source.height - 1f, borderPaint)

            source.recycle()
            return result
        }

        private fun drawPlayTriangle(canvas: Canvas, width: Int, height: Int) {
            val trianglePaint = Paint().apply {
                color = Color.WHITE
                style = Paint.Style.FILL
                isAntiAlias = true
                alpha = 220 // Полупрозрачный
            }

            // Размер треугольника относительно размера изображения
            val triangleSize = minOf(width, height) / 6f
            val centerX = width / 2f
            val centerY = height / 2f

            // Создаем треугольник (play icon)
            val trianglePath = Path().apply {
                moveTo(centerX - triangleSize / 3, centerY - triangleSize / 2)
                lineTo(centerX + triangleSize * 2/3, centerY)
                lineTo(centerX - triangleSize / 3, centerY + triangleSize / 2)
                close()
            }

            // Добавляем тень
            trianglePaint.setShadowLayer(8f, 0f, 2f, Color.argb(150, 0, 0, 0))
            canvas.drawPath(trianglePath, trianglePaint)

            // Очищаем тень для возможных следующих рисований
            trianglePaint.clearShadowLayer()
        }

        private fun drawMovieTitle(canvas: Canvas, title: String, width: Int, height: Int) {
            // Настраиваем paint для текста
            val textPaint = Paint().apply {
                color = Color.WHITE
                textSize = height / 18f // Адаптивный размер
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                // Тень для лучшей читаемости
                setShadowLayer(6f, 2f, 2f, Color.BLACK)
            }

            // Обрезаем текст если слишком длинный
            val displayTitle = if (title.length > 20) {
                "${title.substring(0, 17)}..."
            } else {
                title
            }

            // Рисуем текст внизу с отступом
            val textY = height - (height / 15f)
            canvas.drawText(displayTitle, width / 2f, textY, textPaint)

            // Очищаем тень
            textPaint.clearShadowLayer()
        }

        override fun key(): String {
            return "movie_poster_${title.hashCode()}_${showTriangle}"
        }
    }

    // Создаем placeholder с треугольником и текстом
    private fun createPlaceholderWithText(title: String, context: Context): Drawable {
        return object : Drawable() {
            private val backgroundPaint = Paint().apply {
                color = ContextCompat.getColor(context, R.color.placeholder_gray)
                style = Paint.Style.FILL
            }

            private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 42f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setShadowLayer(4f, 2f, 2f, Color.DKGRAY)
            }

            private val trianglePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.FILL
                alpha = 200
                setShadowLayer(6f, 2f, 2f, Color.DKGRAY)
            }

            override fun draw(canvas: Canvas) {
                val bounds = bounds
                val width = bounds.width()
                val height = bounds.height()

                // 1. Фон
                canvas.drawRect(bounds, backgroundPaint)

                // 2. Треугольник (play icon) по центру
                val triangleSize = minOf(width, height) / 6f
                val centerX = bounds.exactCenterX()
                val centerY = bounds.exactCenterY()

                val trianglePath = Path().apply {
                    moveTo(centerX - triangleSize / 3, centerY - triangleSize / 2)
                    lineTo(centerX + triangleSize * 2/3, centerY)
                    lineTo(centerX - triangleSize / 3, centerY + triangleSize / 2)
                    close()
                }

                canvas.drawPath(trianglePath, trianglePaint)

                // 3. Название внизу
                val displayTitle = if (title.length > 20) {
                    "${title.substring(0, 17)}..."
                } else {
                    title
                }

                val textY = bounds.bottom - 60f
                canvas.drawText(displayTitle, centerX, textY, textPaint)

                // 4. Тонкая рамка
                val borderPaint = Paint().apply {
                    color = Color.argb(100, 255, 255, 255)
                    style = Paint.Style.STROKE
                    strokeWidth = 1f
                }
                canvas.drawRect(bounds, borderPaint)
            }

            override fun setAlpha(alpha: Int) {
                backgroundPaint.alpha = alpha
                textPaint.alpha = alpha
                trianglePaint.alpha = alpha
            }

            override fun setColorFilter(colorFilter: ColorFilter?) {
                backgroundPaint.colorFilter = colorFilter
            }

            override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
        }
    }

    // Создаем drawable для ошибки
    private fun createErrorWithText(title: String, context: Context): Drawable {
        return object : Drawable() {
            private val backgroundPaint = Paint().apply {
                color = ContextCompat.getColor(context, R.color.error_red)
                style = Paint.Style.FILL
            }

            private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 36f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }

            private val errorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.STROKE
                strokeWidth = 8f
            }

            override fun draw(canvas: Canvas) {
                val bounds = bounds
                val width = bounds.width()
                val height = bounds.height()
                val centerX = bounds.exactCenterX()
                val centerY = bounds.exactCenterY()

                // 1. Красный фон
                canvas.drawRect(bounds, backgroundPaint)

                // 2. Значок ошибки (крестик)
                val iconSize = minOf(width, height) / 4f

                // Вертикальная линия
                canvas.drawLine(
                    centerX - iconSize / 2, centerY - iconSize / 2,
                    centerX + iconSize / 2, centerY + iconSize / 2,
                    errorPaint
                )

                // Горизонтальная линия
                canvas.drawLine(
                    centerX + iconSize / 2, centerY - iconSize / 2,
                    centerX - iconSize / 2, centerY + iconSize / 2,
                    errorPaint
                )

                // 3. Текст с названием
                val displayTitle = if (title.length > 15) {
                    "${title.substring(0, 12)}..."
                } else {
                    title
                }

                val textY = bounds.bottom - 40f
                canvas.drawText("Ошибка: $displayTitle", centerX, textY, textPaint)
            }

            override fun setAlpha(alpha: Int) {
                backgroundPaint.alpha = alpha
                textPaint.alpha = alpha
                errorPaint.alpha = alpha
            }

            override fun setColorFilter(colorFilter: ColorFilter?) {
                backgroundPaint.colorFilter = colorFilter
                errorPaint.colorFilter = colorFilter
            }

            override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
        }
    }

    private suspend fun getMovieData(title: String): String {
        return withContext(Dispatchers.IO) {
            var response: Response? = null
            try {
                val encodedTitle = URLEncoder.encode(title, "UTF-8")
                val url = "https://www.omdbapi.com/?t=$encodedTitle&apikey=b3b7386d"

                val request = Request.Builder()
                    .url(url)
                    .build()

                val client = OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()

                response = client.newCall(request).execute()

                if (!response.isSuccessful) {
                    return@withContext "{\"Error\":\"HTTP ${response.code()}\"}"
                }

                response.body()?.string() ?: "{\"Error\":\"Empty response\"}"

            } catch (e: Exception) {
                Log.e("API_ERROR", "Connection Failed: ${e.message}", e)
                "{\"Error\":\"${e.message}\"}"
            } finally {
                response?.close()
            }
        }
    }

    fun Back(view: View) {
        val intent = Intent(this@film_list, main_screen::class.java)
        startActivity(intent)
        finish()
    }
}