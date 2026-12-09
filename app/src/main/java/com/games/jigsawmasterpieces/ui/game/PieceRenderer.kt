package com.games.jigsawmasterpieces.ui.game

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asImageBitmap
import com.games.jigsawmasterpieces.core.GridSize
import com.games.jigsawmasterpieces.core.PathOp
import com.games.jigsawmasterpieces.core.PieceOutline
import com.games.jigsawmasterpieces.core.PuzzleLayout
import kotlin.math.ceil
import kotlin.math.floor

/** Uma peça já recortada; [x],[y] é onde o canto do bitmap fica no tabuleiro (em pixels do tabuleiro). */
class PieceImage(val index: Int, val bitmap: ImageBitmap, val x: Int, val y: Int)

class BoardAssets(
    val full: ImageBitmap,
    val grid: GridSize,
    val pieces: List<PieceImage>,
    /** Contorno de todos os encaixes, em pixels do tabuleiro (desenhado no Fácil e no Médio). */
    val outlines: androidx.compose.ui.graphics.Path = androidx.compose.ui.graphics.Path(),
) {
    val width: Int get() = full.width
    val height: Int get() = full.height
    val cellWidth: Float get() = width.toFloat() / grid.cols
    val cellHeight: Float get() = height.toFloat() / grid.rows
}

object PieceRenderer {

    /** Recorta todas as peças de [source]. Roda fora da thread principal. */
    fun render(source: Bitmap, grid: GridSize, layout: PuzzleLayout): BoardAssets {
        val cellW = source.width.toFloat() / grid.cols
        val cellH = source.height.toFloat() / grid.rows
        val margin = PieceOutline.MARGIN * minOf(cellW, cellH)

        val shader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val shaderMatrix = Matrix()
        val fill = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.shader = shader }
        val shadowStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0x73000000
            strokeWidth = maxOf(1.2f, minOf(cellW, cellH) * 0.035f)
        }
        val lightStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0x47FFFFFF
            strokeWidth = maxOf(0.8f, minOf(cellW, cellH) * 0.015f)
        }

        val pieces = ArrayList<PieceImage>(grid.count)
        val allOutlines = Path()
        for (index in 0 until grid.count) {
            val cellX = grid.col(index) * cellW
            val cellY = grid.row(index) * cellH
            val x = floor(cellX - margin).toInt()
            val y = floor(cellY - margin).toInt()
            val w = ceil(cellX + cellW + margin).toInt() - x
            val h = ceil(cellY + cellH + margin).toInt() - y

            val path = PieceOutline.build(layout.sidesOf(index), cellW, cellH).toAndroidPath()
            allOutlines.addPath(path, cellX, cellY)
            path.offset(cellX - x, cellY - y)

            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            shaderMatrix.setTranslate(-x.toFloat(), -y.toFloat())
            shader.setLocalMatrix(shaderMatrix)
            canvas.drawPath(path, fill)
            canvas.drawPath(path, shadowStroke)
            // brilho fino só do lado de dentro, deslocado para cima/esquerda: dá relevo à peça
            val highlight = Path(path).apply { offset(lightStroke.strokeWidth, lightStroke.strokeWidth) }
            canvas.save()
            canvas.clipPath(path)
            canvas.drawPath(highlight, lightStroke)
            canvas.restore()

            pieces += PieceImage(index, bmp.asImageBitmap(), x, y)
        }
        return BoardAssets(source.asImageBitmap(), grid, pieces, allOutlines.asComposePath())
    }

    fun List<PathOp>.toAndroidPath(): Path = Path().also { p ->
        for (op in this) when (op) {
            is PathOp.MoveTo -> p.moveTo(op.x, op.y)
            is PathOp.LineTo -> p.lineTo(op.x, op.y)
            is PathOp.CubicTo -> p.cubicTo(op.x1, op.y1, op.x2, op.y2, op.x, op.y)
            PathOp.Close -> p.close()
        }
    }
}
