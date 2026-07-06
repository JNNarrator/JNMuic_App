package vip.jnmusic.ui.icons

import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ViewContainer
import com.tencent.kuikly.core.views.Canvas
import kotlin.math.PI

/**
 * 矢量图标名称集合。使用 Canvas 手绘，避免 emoji 在部分平台渲染为 "?"。
 */
object IconName {
    const val SEARCH = "search"
    const val MUSIC = "music"
    const val WARNING = "warning"
    const val CLOCK = "clock"
    const val PLAY = "play"
    const val PAUSE = "pause"
    const val PREV = "prev"
    const val NEXT = "next"
    const val HEART = "heart"
    const val HEART_OUTLINE = "heart_outline"
    const val CLOSE = "close"
    const val TRASH = "trash"
    const val RETRY = "retry"
    const val ARROW_RIGHT = "arrow_right"
    const val LIST = "list"
    const val REPEAT = "repeat"
    const val REPEAT_ONE = "repeat_one"
    const val SHUFFLE = "shuffle"
}

/**
 * 通用矢量图标绘制。
 *
 * @param name        图标名，见 [IconName]
 * @param size        图标边长（pt）
 * @param color       ARGB 颜色（如 0xFF333333L）
 * @param strokeWidth 描边宽度（基于 24 单位的画布坐标系）
 */
fun ViewContainer<*, *>.Icon(
    name: String,
    size: Float = 20f,
    color: Long = 0xFF333333L,
    strokeWidth: Float = 2f
) {
    Canvas({
        attr { width(size); height(size); touchEnable(false) }
    }) { ctx, w, h ->
        val s = if (w < h) w else h
        val scale = s / 24f
        val sw = strokeWidth * scale
        val c = Color(color)
        ctx.strokeStyle(c)
        ctx.fillStyle(c)
        ctx.lineWidth(sw)
        ctx.lineCapRound()
        val twoPi = (2f * PI).toFloat()

        fun p(v: Float): Float = v * scale

        when (name) {
            IconName.SEARCH -> {
                ctx.beginPath()
                ctx.arc(p(10f), p(10f), p(6f), 0f, twoPi, false)
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(14.5f), p(14.5f))
                ctx.lineTo(p(20f), p(20f))
                ctx.stroke()
            }
            IconName.MUSIC -> {
                ctx.beginPath()
                ctx.arc(p(7f), p(18f), p(2.5f), 0f, twoPi, false)
                ctx.fill()
                ctx.beginPath()
                ctx.arc(p(17f), p(15f), p(2.5f), 0f, twoPi, false)
                ctx.fill()
                ctx.beginPath()
                ctx.moveTo(p(9.5f), p(18f))
                ctx.lineTo(p(9.5f), p(6f))
                ctx.lineTo(p(19.5f), p(4f))
                ctx.lineTo(p(19.5f), p(15f))
                ctx.stroke()
            }
            IconName.WARNING -> {
                ctx.beginPath()
                ctx.moveTo(p(12f), p(3.5f))
                ctx.lineTo(p(22f), p(20.5f))
                ctx.lineTo(p(2f), p(20.5f))
                ctx.closePath()
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(12f), p(10f))
                ctx.lineTo(p(12f), p(15f))
                ctx.stroke()
                ctx.beginPath()
                ctx.arc(p(12f), p(17.8f), p(1f), 0f, twoPi, false)
                ctx.fill()
            }
            IconName.CLOCK -> {
                ctx.beginPath()
                ctx.arc(p(12f), p(12f), p(9f), 0f, twoPi, false)
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(12f), p(12f))
                ctx.lineTo(p(12f), p(6.5f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(12f), p(12f))
                ctx.lineTo(p(16f), p(13.5f))
                ctx.stroke()
            }
            IconName.PLAY -> {
                ctx.beginPath()
                ctx.moveTo(p(7f), p(4.5f))
                ctx.lineTo(p(20f), p(12f))
                ctx.lineTo(p(7f), p(19.5f))
                ctx.closePath()
                ctx.fill()
            }
            IconName.PAUSE -> {
                ctx.beginPath()
                ctx.moveTo(p(7f), p(5f))
                ctx.lineTo(p(10f), p(5f))
                ctx.lineTo(p(10f), p(19f))
                ctx.lineTo(p(7f), p(19f))
                ctx.closePath()
                ctx.fill()
                ctx.beginPath()
                ctx.moveTo(p(14f), p(5f))
                ctx.lineTo(p(17f), p(5f))
                ctx.lineTo(p(17f), p(19f))
                ctx.lineTo(p(14f), p(19f))
                ctx.closePath()
                ctx.fill()
            }
            IconName.PREV -> {
                ctx.beginPath()
                ctx.moveTo(p(6f), p(5f))
                ctx.lineTo(p(8.5f), p(5f))
                ctx.lineTo(p(8.5f), p(19f))
                ctx.lineTo(p(6f), p(19f))
                ctx.closePath()
                ctx.fill()
                ctx.beginPath()
                ctx.moveTo(p(20f), p(5f))
                ctx.lineTo(p(20f), p(19f))
                ctx.lineTo(p(10f), p(12f))
                ctx.closePath()
                ctx.fill()
            }
            IconName.NEXT -> {
                ctx.beginPath()
                ctx.moveTo(p(4f), p(5f))
                ctx.lineTo(p(4f), p(19f))
                ctx.lineTo(p(14f), p(12f))
                ctx.closePath()
                ctx.fill()
                ctx.beginPath()
                ctx.moveTo(p(15.5f), p(5f))
                ctx.lineTo(p(18f), p(5f))
                ctx.lineTo(p(18f), p(19f))
                ctx.lineTo(p(15.5f), p(19f))
                ctx.closePath()
                ctx.fill()
            }
            IconName.HEART, IconName.HEART_OUTLINE -> {
                ctx.beginPath()
                ctx.moveTo(p(12f), p(20f))
                ctx.bezierCurveTo(p(2f), p(13.5f), p(3.5f), p(5f), p(9f), p(5f))
                ctx.bezierCurveTo(p(11f), p(5f), p(12f), p(6.5f), p(12f), p(8f))
                ctx.bezierCurveTo(p(12f), p(6.5f), p(13f), p(5f), p(15f), p(5f))
                ctx.bezierCurveTo(p(20.5f), p(5f), p(22f), p(13.5f), p(12f), p(20f))
                ctx.closePath()
                if (name == IconName.HEART) ctx.fill() else ctx.stroke()
            }
            IconName.CLOSE -> {
                ctx.beginPath()
                ctx.moveTo(p(6f), p(6f))
                ctx.lineTo(p(18f), p(18f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(18f), p(6f))
                ctx.lineTo(p(6f), p(18f))
                ctx.stroke()
            }
            IconName.TRASH -> {
                ctx.beginPath()
                ctx.moveTo(p(10f), p(3f))
                ctx.lineTo(p(14f), p(3f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(4f), p(6.5f))
                ctx.lineTo(p(20f), p(6.5f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(6f), p(6.5f))
                ctx.lineTo(p(7.5f), p(20.5f))
                ctx.lineTo(p(16.5f), p(20.5f))
                ctx.lineTo(p(18f), p(6.5f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(10f), p(10f))
                ctx.lineTo(p(10f), p(17f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(14f), p(10f))
                ctx.lineTo(p(14f), p(17f))
                ctx.stroke()
            }
            IconName.RETRY -> {
                val startA = (PI * 0.15f).toFloat()
                val endA = (PI * 1.85f).toFloat()
                ctx.beginPath()
                ctx.arc(p(12f), p(12f), p(8f), startA, endA, false)
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(18.5f), p(4.5f))
                ctx.lineTo(p(19.5f), p(9.5f))
                ctx.lineTo(p(14.5f), p(8.5f))
                ctx.closePath()
                ctx.fill()
            }
            IconName.ARROW_RIGHT -> {
                ctx.beginPath()
                ctx.moveTo(p(9f), p(5f))
                ctx.lineTo(p(16f), p(12f))
                ctx.lineTo(p(9f), p(19f))
                ctx.stroke()
            }
            IconName.LIST -> {
                val ys = floatArrayOf(7f, 12f, 17f)
                for (yy in ys) {
                    ctx.beginPath()
                    ctx.arc(p(5f), p(yy), p(1.2f), 0f, twoPi, false)
                    ctx.fill()
                    ctx.beginPath()
                    ctx.moveTo(p(9f), p(yy))
                    ctx.lineTo(p(20f), p(yy))
                    ctx.stroke()
                }
            }
            IconName.REPEAT -> {
                // 顶部弧线 + 底部弧线 + 两端箭头，形成循环
                ctx.beginPath()
                ctx.moveTo(p(6f), p(8f))
                ctx.lineTo(p(16f), p(8f))
                ctx.stroke()
                ctx.beginPath()
                ctx.arc(p(16f), p(11f), p(3f), (PI * 1.5f).toFloat(), (PI * 0.5f).toFloat(), false)
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(16f), p(14f))
                ctx.lineTo(p(8f), p(14f))
                ctx.stroke()
                ctx.beginPath()
                ctx.arc(p(8f), p(11f), p(3f), (PI * 0.5f).toFloat(), (PI * 1.5f).toFloat(), false)
                ctx.stroke()
                // 起点箭头
                ctx.beginPath()
                ctx.moveTo(p(9f), p(6f))
                ctx.lineTo(p(6f), p(8f))
                ctx.lineTo(p(9f), p(10f))
                ctx.stroke()
                // 终点箭头
                ctx.beginPath()
                ctx.moveTo(p(15f), p(12f))
                ctx.lineTo(p(18f), p(14f))
                ctx.lineTo(p(15f), p(16f))
                ctx.stroke()
            }
            IconName.REPEAT_ONE -> {
                ctx.beginPath()
                ctx.moveTo(p(6f), p(8f))
                ctx.lineTo(p(16f), p(8f))
                ctx.stroke()
                ctx.beginPath()
                ctx.arc(p(16f), p(11f), p(3f), (PI * 1.5f).toFloat(), (PI * 0.5f).toFloat(), false)
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(16f), p(14f))
                ctx.lineTo(p(8f), p(14f))
                ctx.stroke()
                ctx.beginPath()
                ctx.arc(p(8f), p(11f), p(3f), (PI * 0.5f).toFloat(), (PI * 1.5f).toFloat(), false)
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(9f), p(6f))
                ctx.lineTo(p(6f), p(8f))
                ctx.lineTo(p(9f), p(10f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(15f), p(12f))
                ctx.lineTo(p(18f), p(14f))
                ctx.lineTo(p(15f), p(16f))
                ctx.stroke()
                // 中间 "1"
                ctx.beginPath()
                ctx.moveTo(p(11.2f), p(10.5f))
                ctx.lineTo(p(12f), p(9.5f))
                ctx.lineTo(p(12f), p(13.5f))
                ctx.stroke()
            }
            IconName.SHUFFLE -> {
                // 两条交叉的箭头
                ctx.beginPath()
                ctx.moveTo(p(3f), p(7f))
                ctx.lineTo(p(7f), p(7f))
                ctx.lineTo(p(17f), p(17f))
                ctx.lineTo(p(21f), p(17f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(3f), p(17f))
                ctx.lineTo(p(7f), p(17f))
                ctx.lineTo(p(10f), p(14f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(14f), p(10f))
                ctx.lineTo(p(17f), p(7f))
                ctx.lineTo(p(21f), p(7f))
                ctx.stroke()
                // 末端箭头
                ctx.beginPath()
                ctx.moveTo(p(19f), p(5f))
                ctx.lineTo(p(21.5f), p(7f))
                ctx.lineTo(p(19f), p(9f))
                ctx.stroke()
                ctx.beginPath()
                ctx.moveTo(p(19f), p(15f))
                ctx.lineTo(p(21.5f), p(17f))
                ctx.lineTo(p(19f), p(19f))
                ctx.stroke()
            }
        }
    }
}
