package com.games.jigsawmasterpieces.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.games.jigsawmasterpieces.core.Detail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.roundToInt

data class Localized(val pt: String, val en: String) {
    fun get(portuguese: Boolean): String = if (portuguese) pt else en
}

data class ArtCollection(val id: String, val name: Localized)

/** Margens a cortar da imagem (frações), para tirar molduras que vieram no escaneamento. */
data class Trim(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    companion object {
        val NONE = Trim(0f, 0f, 0f, 0f)
    }
}

/** O desafio "Encontre o detalhe" de uma obra. [detail] é relativo à imagem do arquivo (antes do recorte). */
data class ArtDetail(val detail: Detail, val question: Localized, val answer: Localized)

data class Artwork(
    val id: String,
    val collectionId: String,
    val file: String,
    val artist: String,
    val year: String,
    val title: Localized,
    val fact: Localized,
    val premium: Boolean,
    val trim: Trim = Trim.NONE,
    val detail: ArtDetail? = null,
)

data class Catalog(val collections: List<ArtCollection>, val artworks: List<Artwork>) {
    fun artwork(id: String): Artwork? = artworks.firstOrNull { it.id == id }

    fun collection(id: String): ArtCollection? = collections.firstOrNull { it.id == id }

    /** Ids das obras por coleção, na ordem do catálogo (salas do museu). */
    val museum: List<Pair<String, List<String>>> by lazy {
        grouped().map { (c, arts) -> c.id to arts.map { it.id } }
    }

    /** A obra premium de uma coleção (liberada ao completar a sala). */
    fun premiumOf(collectionId: String): Artwork? = artworks.firstOrNull { it.collectionId == collectionId && it.premium }

    /** Coleções na ordem do catálogo, só com as que têm obras. */
    fun grouped(): List<Pair<ArtCollection, List<Artwork>>> =
        collections.map { c -> c to artworks.filter { it.collectionId == c.id } }.filter { it.second.isNotEmpty() }

    companion object {
        val EMPTY = Catalog(emptyList(), emptyList())
    }
}

/** Imagens das obras; separado em interface para os Previews usarem imagens geradas. */
interface ArtImages {
    /** Proporção (largura/altura) do tabuleiro desta obra, já limitada entre 3:5 e 2:1. */
    suspend fun boardAspect(artwork: Artwork): Float?

    suspend fun thumbnail(artwork: Artwork, maxSidePx: Int): ImageBitmap?

    /** Imagem recortada no centro para [boardAspect], com o lado maior igual a [maxSide]. */
    suspend fun board(artwork: Artwork, maxSide: Int): Bitmap?

    /** O detalhe da obra em coordenadas do tabuleiro (depois do corte de margem e do recorte central). */
    suspend fun boardDetail(artwork: Artwork): Detail?
}

class CatalogRepository(private val context: Context) : ArtImages {

    private val thumbCache = object : LruCache<String, ImageBitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
    }
    private val aspectCache = HashMap<String, Float>()

    @Volatile
    private var cached: Catalog? = null

    suspend fun load(): Catalog = cached ?: withContext(Dispatchers.IO) {
        val available = context.assets.list("puzzles")?.toSet().orEmpty()
        val json = JSONObject(context.assets.open("puzzles/catalog.json").bufferedReader().use { it.readText() })
        val collections = json.getJSONArray("collections").let { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ArtCollection(o.getString("id"), o.getJSONObject("name").localized())
            }
        }
        val artworks = json.getJSONArray("artworks").let { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Artwork(
                    id = o.getString("id"),
                    collectionId = o.getString("collection"),
                    file = o.getString("file"),
                    artist = o.getString("artist"),
                    year = o.getString("year"),
                    title = o.getJSONObject("title").localized(),
                    fact = o.getJSONObject("fact").localized(),
                    premium = o.optBoolean("premium", false),
                    trim = o.optJSONArray("trim")?.let { t ->
                        Trim(t.getDouble(0).toFloat(), t.getDouble(1).toFloat(), t.getDouble(2).toFloat(), t.getDouble(3).toFloat())
                    } ?: Trim.NONE,
                    detail = o.optJSONObject("detail")?.let { d ->
                        ArtDetail(
                            Detail(d.getDouble("x").toFloat(), d.getDouble("y").toFloat(), d.getDouble("r").toFloat()),
                            d.getJSONObject("question").localized(),
                            d.getJSONObject("answer").localized(),
                        )
                    },
                )
            }
        }.filter { it.file.substringAfterLast('/') in available }
        Catalog(collections, artworks).also { cached = it }
    }

    override suspend fun boardAspect(artwork: Artwork): Float? {
        synchronized(aspectCache) { aspectCache[artwork.id] }?.let { return it }
        return withContext(Dispatchers.IO) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            runCatching { context.assets.open(artwork.file).use { BitmapFactory.decodeStream(it, null, bounds) } }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                null
            } else {
                val t = artwork.trim
                val w = bounds.outWidth * (1f - t.left - t.right)
                val h = bounds.outHeight * (1f - t.top - t.bottom)
                val aspect = clampAspect(w / h)
                synchronized(aspectCache) { aspectCache[artwork.id] = aspect }
                aspect
            }
        }
    }

    override suspend fun thumbnail(artwork: Artwork, maxSidePx: Int): ImageBitmap? {
        val key = "${artwork.id}@$maxSidePx"
        thumbCache.get(key)?.let { return it }
        return withContext(Dispatchers.IO) {
            decodeSampled(artwork.file, maxSidePx)?.let { decoded ->
                val bmp = applyTrim(decoded, artwork.trim)
                val scale = maxSidePx.toFloat() / maxOf(bmp.width, bmp.height)
                val scaled = if (scale < 1f) {
                    Bitmap.createScaledBitmap(bmp, (bmp.width * scale).roundToInt(), (bmp.height * scale).roundToInt(), true)
                } else bmp
                scaled.asImageBitmap().also { thumbCache.put(key, it) }
            }
        }
    }

    override suspend fun board(artwork: Artwork, maxSide: Int): Bitmap? = withContext(Dispatchers.IO) {
        val aspect = boardAspect(artwork) ?: return@withContext null
        val source = decodeSampled(artwork.file, maxSide)?.let { applyTrim(it, artwork.trim) } ?: return@withContext null
        val (w, h) = boardSize(aspect, maxSide)
        // recorte central da imagem original para a proporção do tabuleiro
        val srcAspect = source.width.toFloat() / source.height
        val crop = if (srcAspect > aspect) {
            val cw = (source.height * aspect).roundToInt()
            Rect((source.width - cw) / 2, 0, (source.width - cw) / 2 + cw, source.height)
        } else {
            val ch = (source.width / aspect).roundToInt()
            Rect(0, (source.height - ch) / 2, source.width, (source.height - ch) / 2 + ch)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        Canvas(out).drawBitmap(source, crop, Rect(0, 0, w, h), Paint(Paint.FILTER_BITMAP_FLAG))
        if (source !== out) source.recycle()
        out
    }

    override suspend fun boardDetail(artwork: Artwork): Detail? {
        val d = artwork.detail?.detail ?: return null
        val (w, h) = sourceSize(artwork) ?: return null
        val crop = boardCrop(w.toFloat(), h.toFloat(), artwork.trim, boardAspect(artwork) ?: return null)
        return d.inCrop(crop[0], crop[1], crop[2], crop[3])
    }

    private suspend fun sourceSize(artwork: Artwork): Pair<Int, Int>? = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching { context.assets.open(artwork.file).use { BitmapFactory.decodeStream(it, null, bounds) } }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null else bounds.outWidth to bounds.outHeight
    }

    private fun applyTrim(bmp: Bitmap, t: Trim): Bitmap {
        if (t == Trim.NONE) return bmp
        val x = (bmp.width * t.left).roundToInt()
        val y = (bmp.height * t.top).roundToInt()
        val w = (bmp.width * (1f - t.left - t.right)).roundToInt().coerceAtMost(bmp.width - x)
        val h = (bmp.height * (1f - t.top - t.bottom)).roundToInt().coerceAtMost(bmp.height - y)
        return Bitmap.createBitmap(bmp, x, y, w, h)
    }

    private fun decodeSampled(file: String, targetMaxSide: Int): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(file).use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= targetMaxSide) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.assets.open(file).use { BitmapFactory.decodeStream(it, null, opts) }
    }.getOrNull()

    private fun JSONObject.localized() = Localized(pt = getString("pt"), en = getString("en"))

    companion object {
        const val MIN_ASPECT = 0.6f
        const val MAX_ASPECT = 2.0f

        fun clampAspect(aspect: Float): Float = aspect.coerceIn(MIN_ASPECT, MAX_ASPECT)

        /**
         * O retângulo do tabuleiro em frações da imagem original [w]x[h]: primeiro tira as margens
         * ([trim]), depois recorta no centro para a proporção [aspect]. Devolve [esq, topo, dir, baixo].
         */
        fun boardCrop(w: Float, h: Float, trim: Trim, aspect: Float): FloatArray {
            var l = trim.left
            var t = trim.top
            var r = 1f - trim.right
            var b = 1f - trim.bottom
            val tw = (r - l) * w
            val th = (b - t) * h
            if (tw / th > aspect) {
                val keep = th * aspect / w
                val cut = ((r - l) - keep) / 2f
                l += cut
                r -= cut
            } else {
                val keep = tw / aspect / h
                val cut = ((b - t) - keep) / 2f
                t += cut
                b -= cut
            }
            return floatArrayOf(l, t, r, b)
        }

        fun boardSize(aspect: Float, maxSide: Int): Pair<Int, Int> =
            if (aspect >= 1f) maxSide to (maxSide / aspect).roundToInt()
            else (maxSide * aspect).roundToInt() to maxSide
    }
}
