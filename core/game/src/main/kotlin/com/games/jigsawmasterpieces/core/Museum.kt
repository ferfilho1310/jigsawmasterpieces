package com.games.jigsawmasterpieces.core

/** Moldura do quadro no museu, pelo maior nível concluído da obra. */
enum class Frame(val level: PieceCountLevel) {
    WOOD(PieceCountLevel.EASY),
    BRONZE(PieceCountLevel.MEDIUM),
    SILVER(PieceCountLevel.HARD),
    GOLD(PieceCountLevel.EXPERT),
    MASTERPIECE(PieceCountLevel.MASTER);

    companion object {
        /** null = obra ainda não montada (moldura vazia no museu). */
        fun of(completed: Set<PieceCountLevel>): Frame? =
            completed.maxByOrNull { it.ordinal }?.let { best -> entries.first { it.level == best } }

        /** A moldura nova, se concluir [level] melhorar a moldura atual; senão null. */
        fun upgrade(before: Set<PieceCountLevel>, level: PieceCountLevel): Frame? {
            val old = of(before)
            val new = of(before + level)
            return if (new != null && (old == null || new.ordinal > old.ordinal)) new else null
        }
    }
}

/** Uma sala do museu: quantas obras da coleção já têm moldura. */
data class RoomProgress(val collectionId: String, val total: Int, val framed: Int) {
    val isComplete: Boolean get() = total > 0 && framed == total
    val missing: Int get() = total - framed
}

object MuseumRules {
    /** Dicas guardadas ganhas ao completar uma sala. */
    const val ROOM_REWARD_HINTS = 5

    fun rooms(
        artworksByCollection: List<Pair<String, List<String>>>,
        completed: (artworkId: String) -> Set<PieceCountLevel>,
    ): List<RoomProgress> = artworksByCollection.map { (collection, ids) ->
        RoomProgress(collection, ids.size, ids.count { completed(it).isNotEmpty() })
    }

    /**
     * A sala que acabou de ficar completa quando [artworkId] ganhou sua primeira moldura, ou null.
     * [completedBefore] é o estado antes desta vitória.
     */
    fun roomCompletedBy(
        artworkId: String,
        artworksByCollection: List<Pair<String, List<String>>>,
        completedBefore: (String) -> Set<PieceCountLevel>,
    ): String? {
        if (completedBefore(artworkId).isNotEmpty()) return null
        val (collection, ids) = artworksByCollection.firstOrNull { artworkId in it.second } ?: return null
        val othersFramed = ids.filter { it != artworkId }.all { completedBefore(it).isNotEmpty() }
        return if (othersFramed) collection else null
    }
}
