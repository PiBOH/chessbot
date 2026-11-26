package com.piboh.chessbot.engine.chess

import kotlin.math.abs

const val WHITE = 1
const val BLACK = -1

const val MATE = 100_000
private const val INF = 1_000_000

enum class PieceType(val letter: Char, val value: Int) {
    PAWN('p', 100),
    KNIGHT('n', 320),
    BISHOP('b', 330),
    ROOK('r', 500),
    QUEEN('q', 900),
    KING('k', 20_000);

    companion object {
        fun fromLetter(char: Char): PieceType? = entries.firstOrNull { it.letter == char.lowercaseChar() }
    }
}

/** Board squares are 0 (a1) through 63 (h8). Pieces are `(type.ordinal + 1) * color`. */
data class Move(val from: Int, val to: Int, val promotion: Char? = null) {
    fun toUci(): String = buildString {
        append(fileChar(from)).append(rankChar(from))
        append(fileChar(to)).append(rankChar(to))
        promotion?.let { append(it.lowercaseChar()) }
    }

    companion object {
        fun fromUci(uci: String): Move? {
            if (uci.length < 4) return null
            val from = squareOf(uci[0], uci[1]) ?: return null
            val to = squareOf(uci[2], uci[3]) ?: return null
            return Move(from, to, uci.getOrNull(4)?.takeIf { it.isLetter() })
        }
    }
}

fun fileChar(square: Int): Char = 'a' + square % 8
fun rankChar(square: Int): Char = '1' + square / 8
fun squareName(square: Int): String = "${fileChar(square)}${rankChar(square)}"

fun squareOf(file: Char, rank: Char): Int? {
    val f = file.lowercaseChar() - 'a'
    val r = rank - '1'
    if (f !in 0..7 || r !in 0..7) return null
    return r * 8 + f
}

fun pieceCode(type: PieceType, color: Int): Int = (type.ordinal + 1) * color

class Position private constructor(
    private val board: IntArray,
    val whiteToMove: Boolean,
    val castling: String,
    val ep: Int,
    val halfmove: Int,
    val fullmove: Int,
) {
    operator fun get(index: Int): Int = board[index]

    fun typeAt(index: Int): PieceType? {
        val code = board[index]
        return if (code == 0) null else PieceType.entries[abs(code) - 1]
    }

    fun fen(): String = buildString {
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val code = board[rank * 8 + file]
                if (code == 0) {
                    empty++
                    continue
                }
                if (empty > 0) {
                    append(empty)
                    empty = 0
                }
                val letter = PieceType.entries[abs(code) - 1].letter
                append(if (code > 0) letter.uppercaseChar() else letter)
            }
            if (empty > 0) append(empty)
            if (rank > 0) append('/')
        }
        append(if (whiteToMove) " w " else " b ")
        append(castling.ifEmpty { "-" })
        append(' ').append(if (ep >= 0) squareName(ep) else "-")
        append(' ').append(halfmove).append(' ').append(fullmove)
    }

    fun isInCheck(side: Int): Boolean {
        val king = board.indexOfFirst { it == pieceCode(PieceType.KING, side) }
        return king >= 0 && isAttacked(king, -side)
    }

    fun isAttacked(square: Int, by: Int): Boolean {
        val f0 = square % 8
        val r0 = square / 8
        val pawnRow = r0 - by
        for (df in intArrayOf(-1, 1)) {
            val f = f0 + df
            if (f in 0..7 && pawnRow in 0..7 && board[pawnRow * 8 + f] == pieceCode(PieceType.PAWN, by)) return true
        }
        for (step in KNIGHT_STEPS) {
            val f = f0 + step[0]
            val r = r0 + step[1]
            if (f in 0..7 && r in 0..7 && board[r * 8 + f] == pieceCode(PieceType.KNIGHT, by)) return true
        }
        for (step in KING_STEPS) {
            val f = f0 + step[0]
            val r = r0 + step[1]
            if (f in 0..7 && r in 0..7 && board[r * 8 + f] == pieceCode(PieceType.KING, by)) return true
        }
        if (attackedBySlider(square, by, ROOK_DIRS, PieceType.ROOK)) return true
        return attackedBySlider(square, by, BISHOP_DIRS, PieceType.BISHOP)
    }

    private fun attackedBySlider(square: Int, by: Int, dirs: Array<IntArray>, slider: PieceType): Boolean {
        val f0 = square % 8
        val r0 = square / 8
        for (dir in dirs) {
            var f = f0 + dir[0]
            var r = r0 + dir[1]
            while (f in 0..7 && r in 0..7) {
                val code = board[r * 8 + f]
                if (code != 0) {
                    val type = PieceType.entries[abs(code) - 1]
                    if (code * by > 0 && (type == slider || type == PieceType.QUEEN)) return true
                    break
                }
                f += dir[0]
                r += dir[1]
            }
        }
        return false
    }

    fun legalMoves(): List<Move> {
        val side = if (whiteToMove) WHITE else BLACK
        val moves = ArrayList<Move>(48)
        for (from in 0 until 64) {
            val code = board[from]
            if (code == 0 || code * side < 0) continue
            when (PieceType.entries[abs(code) - 1]) {
                PieceType.PAWN -> pawnMoves(from, side, moves)
                PieceType.KNIGHT -> stepMoves(from, KNIGHT_STEPS, side, moves)
                PieceType.KING -> {
                    stepMoves(from, KING_STEPS, side, moves)
                    castlingMoves(side, moves)
                }
                PieceType.BISHOP -> slideMoves(from, BISHOP_DIRS, side, moves)
                PieceType.ROOK -> slideMoves(from, ROOK_DIRS, side, moves)
                PieceType.QUEEN -> slideMoves(from, QUEEN_DIRS, side, moves)
            }
        }
        return moves.filter { !after(it).isInCheck(side) }
    }

    private fun pawnMoves(from: Int, side: Int, out: MutableList<Move>) {
        val file = from % 8
        val rank = from / 8
        val promotionRank = if (side == WHITE) 7 else 0
        val one = from + side * 8
        if (one in 0..63 && board[one] == 0) {
            addPawn(from, one, promotionRank, out)
            val two = from + side * 16
            val startRank = if (side == WHITE) 1 else 6
            if (rank == startRank && board[two] == 0) out += Move(from, two)
        }
        for (df in intArrayOf(-1, 1)) {
            val f = file + df
            if (f !in 0..7) continue
            val to = one + df
            if (to !in 0..63) continue
            val target = board[to]
            if (target != 0 && target * side < 0) addPawn(from, to, promotionRank, out)
            else if (target == 0 && to == ep) out += Move(from, to)
        }
    }

    private fun addPawn(from: Int, to: Int, promotionRank: Int, out: MutableList<Move>) {
        if (to / 8 != promotionRank) {
            out += Move(from, to)
            return
        }
        for (promotion in listOf('q', 'r', 'b', 'n')) out += Move(from, to, promotion)
    }

    private fun stepMoves(from: Int, steps: Array<IntArray>, side: Int, out: MutableList<Move>) {
        val f0 = from % 8
        val r0 = from / 8
        for (step in steps) {
            val f = f0 + step[0]
            val r = r0 + step[1]
            if (f !in 0..7 || r !in 0..7) continue
            val to = r * 8 + f
            if (board[to] * side <= 0) out += Move(from, to)
        }
    }

    private fun slideMoves(from: Int, dirs: Array<IntArray>, side: Int, out: MutableList<Move>) {
        val f0 = from % 8
        val r0 = from / 8
        for (dir in dirs) {
            var f = f0 + dir[0]
            var r = r0 + dir[1]
            while (f in 0..7 && r in 0..7) {
                val to = r * 8 + f
                val target = board[to]
                if (target * side > 0) break
                out += Move(from, to)
                if (target != 0) break
                f += dir[0]
                r += dir[1]
            }
        }
    }

    private fun castlingMoves(side: Int, out: MutableList<Move>) {
        val kingFrom = if (side == WHITE) 4 else 60
        if (board[kingFrom] != pieceCode(PieceType.KING, side)) return
        val enemy = -side
        if (isAttacked(kingFrom, enemy)) return
        if (side == WHITE) {
            if (castling.contains('K') && board[5] == 0 && board[6] == 0 &&
                board[7] == pieceCode(PieceType.ROOK, WHITE) && !isAttacked(5, enemy) && !isAttacked(6, enemy)
            ) out += Move(4, 6)
            if (castling.contains('Q') && board[3] == 0 && board[2] == 0 && board[1] == 0 &&
                board[0] == pieceCode(PieceType.ROOK, WHITE) && !isAttacked(3, enemy) && !isAttacked(2, enemy)
            ) out += Move(4, 2)
        } else {
            if (castling.contains('k') && board[61] == 0 && board[62] == 0 &&
                board[63] == pieceCode(PieceType.ROOK, BLACK) && !isAttacked(61, enemy) && !isAttacked(62, enemy)
            ) out += Move(60, 62)
            if (castling.contains('q') && board[59] == 0 && board[58] == 0 && board[57] == 0 &&
                board[56] == pieceCode(PieceType.ROOK, BLACK) && !isAttacked(59, enemy) && !isAttacked(58, enemy)
            ) out += Move(60, 58)
        }
    }

    fun after(move: Move): Position {
        val next = board.copyOf()
        val moving = next[move.from]
        val side = if (moving > 0) WHITE else BLACK
        val type = PieceType.entries[abs(moving) - 1]
        val enPassant = type == PieceType.PAWN && move.to == ep && next[move.to] == 0
        val capture = next[move.to] != 0 || enPassant

        next[move.from] = 0
        if (enPassant) next[move.to - side * 8] = 0
        next[move.to] = move.promotion?.let { pieceCode(PieceType.fromLetter(it)!!, side) } ?: moving

        if (type == PieceType.KING && abs(move.to - move.from) == 2) {
            if (move.to > move.from) {
                next[move.from + 1] = next[move.from + 3]
                next[move.from + 3] = 0
            } else {
                next[move.from - 1] = next[move.from - 4]
                next[move.from - 4] = 0
            }
        }

        var rights = castling
        if (type == PieceType.KING) {
            rights = if (side == WHITE) rights.replace("K", "").replace("Q", "")
            else rights.replace("k", "").replace("q", "")
        }
        if (move.from == 0 || move.to == 0) rights = rights.replace("Q", "")
        if (move.from == 7 || move.to == 7) rights = rights.replace("K", "")
        if (move.from == 56 || move.to == 56) rights = rights.replace("q", "")
        if (move.from == 63 || move.to == 63) rights = rights.replace("k", "")

        val nextEp = if (type == PieceType.PAWN && abs(move.to - move.from) == 16) (move.from + move.to) / 2 else -1
        return Position(
            board = next,
            whiteToMove = side == BLACK,
            castling = rights.ifEmpty { "-" },
            ep = nextEp,
            halfmove = if (type == PieceType.PAWN || capture) 0 else halfmove + 1,
            fullmove = if (side == BLACK) fullmove + 1 else fullmove,
        )
    }

    companion object {
        val START: Position = fromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")!!

        fun fromFen(fen: String): Position? {
            val parts = fen.trim().split(Regex("\\s+"))
            if (parts.size < 2) return null
            val board = IntArray(64)
            val rows = parts[0].split('/')
            if (rows.size != 8) return null
            for ((rowIndex, row) in rows.withIndex()) {
                var file = 0
                for (char in row) {
                    if (char.isDigit()) {
                        file += char.digitToInt()
                        continue
                    }
                    val type = PieceType.fromLetter(char) ?: return null
                    if (file !in 0..7) return null
                    board[(7 - rowIndex) * 8 + file] = pieceCode(type, if (char.isUpperCase()) WHITE else BLACK)
                    file++
                }
                if (file != 8) return null
            }
            val whiteToMove = when (parts[1]) {
                "w" -> true
                "b" -> false
                else -> return null
            }
            if (board.count { it == pieceCode(PieceType.KING, WHITE) } != 1) return null
            if (board.count { it == pieceCode(PieceType.KING, BLACK) } != 1) return null
            val ep = parts.getOrNull(3)?.takeIf { it.length == 2 }?.let { squareOf(it[0], it[1]) } ?: -1
            return Position(
                board = board,
                whiteToMove = whiteToMove,
                castling = parts.getOrNull(2)?.takeIf { it != "-" } ?: "-",
                ep = ep,
                halfmove = parts.getOrNull(4)?.toIntOrNull() ?: 0,
                fullmove = parts.getOrNull(5)?.toIntOrNull() ?: 1,
            )
        }
    }
}

private val KNIGHT_STEPS = arrayOf(
    intArrayOf(1, 2), intArrayOf(2, 1), intArrayOf(2, -1), intArrayOf(1, -2),
    intArrayOf(-1, -2), intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, 2),
)
private val KING_STEPS = arrayOf(
    intArrayOf(0, 1), intArrayOf(1, 1), intArrayOf(1, 0), intArrayOf(1, -1),
    intArrayOf(0, -1), intArrayOf(-1, -1), intArrayOf(-1, 0), intArrayOf(-1, 1),
)
private val ROOK_DIRS = arrayOf(intArrayOf(0, 1), intArrayOf(1, 0), intArrayOf(0, -1), intArrayOf(-1, 0))
private val BISHOP_DIRS = arrayOf(intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, -1), intArrayOf(-1, 1))
private val QUEEN_DIRS = ROOK_DIRS + BISHOP_DIRS

private val CENTER = IntArray(64) { square ->
    val distance = abs(square % 8 - 3) + abs(square / 8 - 3)
    (6 - distance) * 2
}

fun evaluate(position: Position): Int {
    var score = 0
    for (square in 0 until 64) {
        val code = position[square]
        if (code == 0) continue
        val type = PieceType.entries[abs(code) - 1]
        val sign = if (code > 0) 1 else -1
        var value = type.value
        if (type != PieceType.KING) value += CENTER[if (sign > 0) square else 63 - square]
        if (type == PieceType.PAWN) value += if (sign > 0) square / 8 * 4 else (7 - square / 8) * 4
        score += sign * value
    }
    return score
}

data class SearchResult(val evalCp: Int, val depth: Int, val bestMove: Move?, val nodes: Long)

object Searcher {
    fun search(position: Position, maxDepth: Int, timeBudgetMs: Long = 1_500): SearchResult {
        val deadline = System.currentTimeMillis() + timeBudgetMs
        var best = SearchResult(0, 0, null, 0)
        for (depth in 1..maxDepth.coerceIn(1, 32)) {
            val iteration = rootSearch(position, depth, deadline) ?: break
            best = iteration
            if (iteration.bestMove == null || iteration.evalCp >= MATE - 100) break
        }
        return best
    }

    private class Context(val deadline: Long) {
        var nodes = 0L
        var aborted = false
    }

    private fun rootSearch(position: Position, depth: Int, deadline: Long): SearchResult? {
        val context = Context(deadline)
        val side = if (position.whiteToMove) WHITE else BLACK
        var alpha = -INF
        var bestScore = -INF
        var bestMove: Move? = null
        for (move in order(position, position.legalMoves())) {
            val score = -negamax(position.after(move), depth - 1, -INF, -alpha, context, 1)
            if (context.aborted) return null
            if (score > bestScore) {
                bestScore = score
                bestMove = move
            }
            if (score > alpha) alpha = score
        }
        if (bestMove == null) {
            val score = if (position.isInCheck(side)) -MATE else 0
            return SearchResult(score, depth, null, context.nodes)
        }
        return SearchResult(bestScore, depth, bestMove, context.nodes)
    }

    private fun negamax(position: Position, depth: Int, alphaIn: Int, betaIn: Int, context: Context, ply: Int): Int {
        context.nodes++
        if (context.nodes and 0x7FF == 0L && System.currentTimeMillis() > context.deadline) {
            context.aborted = true
            return 0
        }
        val side = if (position.whiteToMove) WHITE else BLACK
        if (depth <= 0) return evaluate(position) * side
        val moves = position.legalMoves()
        if (moves.isEmpty()) return if (position.isInCheck(side)) -MATE + ply else 0

        var alpha = alphaIn
        var beta = betaIn
        var best = -INF
        for (move in order(position, moves)) {
            val score = -negamax(position.after(move), depth - 1, -beta, -alpha, context, ply + 1)
            if (context.aborted) return 0
            if (score > best) best = score
            if (score > alpha) alpha = score
            if (alpha >= beta) break
        }
        return best
    }

    private fun order(position: Position, moves: List<Move>): List<Move> = moves.sortedByDescending { move ->
        val victim = position[move.to]
        val attacker = position[move.from]
        when {
            victim != 0 -> 10_000 + abs(victim) * 10 - abs(attacker)
            move.promotion != null -> 9_000
            else -> 0
        }
    }
}
