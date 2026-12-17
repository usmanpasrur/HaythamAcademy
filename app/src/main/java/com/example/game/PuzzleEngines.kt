package com.example.game

import kotlin.math.abs
import kotlin.random.Random

// 1. Vertical / Equation Math Problem (Sprint & Ability)
data class MathProblem(
    val topLine: String,
    val bottomLine: String,
    val promptLabel: String,
    val answer: Int,
    val isStacked: Boolean
)

// 2. Fastest Fingers 4-Choice Problem
data class ChoiceProblem(
    val prompt: String,
    val options: List<Int>,
    val correctAnswer: Int
)

// 3. Flash Anzan Sequence
data class FlashAnzanPuzzle(
    val steps: List<Int>,
    val totalSum: Int
)

// 4. Mind Snap Memory Grid
data class MindSnapPuzzle(
    val gridSize: Int,
    val targets: Set<Int>
)

// 5. KenKen 4x4 Puzzle
data class KenKenCage(
    val id: Int,
    val cells: List<Int>,
    val operator: Char, // '+', '-', '×', '÷', ' '
    val target: Int
)

data class KenKenPuzzle(
    val size: Int = 4,
    val solution: List<Int>,
    val cages: List<KenKenCage>,
    val cellToCageId: Map<Int, Int>
)

// 6. Gravity Balance Physics Puzzle
data class BeamMass(
    val id: Int,
    val massKg: Int,
    val position: Int?, // -4..-1 or +1..+4; null means in tray
    val fixedAnchor: Boolean
)

data class GravityBalancePuzzle(
    val anchors: List<BeamMass>,
    val trayMasses: List<BeamMass>
) {
    companion object {
        fun computeNetTorque(placed: List<BeamMass>): Int {
            return placed.sumOf { (it.position ?: 0) * it.massKg }
        }
    }
}

// 7. Operator Blitz Strategy Puzzle
data class OperatorBlitzPuzzle(
    val numbers: List<Int>,
    val target: Int,
    val solutionOps: List<Char>
)

object PuzzleGenerators {

    fun nextSprintProblem(difficulty: Int, random: Random = Random): MathProblem {
        val tier = difficulty.coerceIn(0, 12)
        val opRoll = random.nextInt(100)
        return when {
            opRoll < 32 -> {
                val maxVal = 25 + tier * 8
                val a = random.nextInt(11, maxVal)
                val b = random.nextInt(6, maxVal)
                MathProblem(topLine = "$a", bottomLine = "+ $b", promptLabel = "SUM", answer = a + b, isStacked = true)
            }
            opRoll < 64 -> {
                val maxVal = 35 + tier * 10
                val a = random.nextInt(18, maxVal)
                val b = random.nextInt(4, a - 1)
                MathProblem(topLine = "$a", bottomLine = "- $b", promptLabel = "DIFFERENCE", answer = a - b, isStacked = true)
            }
            opRoll < 86 -> {
                val a = random.nextInt(3, 13 + tier / 2)
                val b = random.nextInt(3, 12 + tier / 2)
                MathProblem(topLine = "$a", bottomLine = "× $b", promptLabel = "PRODUCT", answer = a * b, isStacked = true)
            }
            else -> {
                val divisor = random.nextInt(3, 12 + tier / 3)
                val quotient = random.nextInt(4, 15 + tier)
                val dividend = divisor * quotient
                MathProblem(topLine = "$dividend", bottomLine = "÷ $divisor", promptLabel = "QUOTIENT", answer = quotient, isStacked = true)
            }
        }
    }

    fun nextAbilityProblem(difficulty: Int, random: Random = Random): MathProblem {
        val tier = difficulty.coerceIn(0, 10)
        return when (random.nextInt(4)) {
            0 -> {
                // Missing operand: a × ? = prod
                val a = random.nextInt(4, 14 + tier / 2)
                val missing = random.nextInt(3, 14 + tier / 2)
                val prod = a * missing
                MathProblem("$a × ? = $prod", "", "FIND ?", missing, isStacked = false)
            }
            1 -> {
                // Percentage: 25% of 80
                val pctChoices = listOf(10, 20, 25, 50, 75)
                val pct = pctChoices.random(random)
                val base = when (pct) {
                    25, 75 -> random.nextInt(2, 16) * 4
                    20 -> random.nextInt(2, 18) * 5
                    50 -> random.nextInt(4, 40) * 2
                    else -> random.nextInt(3, 25) * 10
                }
                MathProblem("$pct% of $base", "", "PERCENTAGE", (pct * base) / 100, isStacked = false)
            }
            2 -> {
                // Squares + offset
                val n = random.nextInt(4, 14 + tier / 2)
                val offset = random.nextInt(2, 15)
                MathProblem("${n}² + $offset", "", "COMPUTE", n * n + offset, isStacked = false)
            }
            else -> {
                // Two-step arithmetic
                val a = random.nextInt(4, 12)
                val b = random.nextInt(3, 11)
                val c = random.nextInt(2, 18)
                MathProblem("$a × $b − $c", "", "ORDER OF OPS", a * b - c, isStacked = false)
            }
        }
    }

    fun nextFastestFingers(difficulty: Int, random: Random = Random): ChoiceProblem {
        val problem = if (difficulty % 3 == 2) {
            nextAbilityProblem(difficulty, random)
        } else {
            nextSprintProblem(difficulty, random)
        }
        val prompt = if (problem.isStacked) "${problem.topLine} ${problem.bottomLine}" else problem.topLine
        val ans = problem.answer
        val candidates = linkedSetOf(ans)
        val offsets = listOf(-10, 10, -2, 2, -1, 1, -4, 4, 6, -6, 12)
        while (candidates.size < 4) {
            val delta = offsets.random(random)
            val candidate = (ans + delta).coerceAtLeast(1)
            if (candidate != ans) candidates.add(candidate)
        }
        return ChoiceProblem(
            prompt = prompt,
            options = candidates.shuffled(random),
            correctAnswer = ans
        )
    }

    fun nextFlashAnzan(roundIndex: Int, random: Random = Random): FlashAnzanPuzzle {
        val count = (3 + roundIndex / 2).coerceIn(3, 6)
        val steps = mutableListOf<Int>()
        var running = 0
        repeat(count) { i ->
            val mag = random.nextInt(4, 24 + roundIndex * 3)
            val value = if (i > 0 && running > mag + 4 && random.nextBoolean()) -mag else mag
            running += value
            steps.add(value)
        }
        return FlashAnzanPuzzle(steps = steps, totalSum = running)
    }

    fun nextMindSnap(roundIndex: Int, random: Random = Random): MindSnapPuzzle {
        val gridSize = if (roundIndex < 2) 4 else 5
        val totalCells = gridSize * gridSize
        val targetCount = (4 + roundIndex).coerceIn(4, 10)
        val indices = (0 until totalCells).shuffled(random).take(targetCount).toSet()
        return MindSnapPuzzle(gridSize = gridSize, targets = indices)
    }

    fun nextKenKen4x4(random: Random = Random): KenKenPuzzle {
        val size = 4
        val base = listOf(
            listOf(1, 2, 3, 4),
            listOf(2, 1, 4, 3),
            listOf(3, 4, 1, 2),
            listOf(4, 3, 2, 1)
        )
        val rowOrder = (0 until 4).shuffled(random)
        val colOrder = (0 until 4).shuffled(random)
        val digitMap = (1..4).shuffled(random)

        val grid = MutableList(16) { 0 }
        for (r in 0 until 4) {
            for (c in 0 until 4) {
                val baseVal = base[rowOrder[r]][colOrder[c]]
                grid[r * 4 + c] = digitMap[baseVal - 1]
            }
        }

        // Partition 16 cells into contiguous cages of 1..3 cells
        val visited = BooleanArray(16)
        val cages = mutableListOf<KenKenCage>()
        val cellToCage = mutableMapOf<Int, Int>()
        var cageId = 0

        for (cell in (0 until 16).shuffled(random)) {
            if (visited[cell]) continue
            visited[cell] = true
            val members = mutableListOf(cell)
            val desiredSize = if (random.nextInt(10) < 2) 1 else if (random.nextInt(10) < 7) 2 else 3

            while (members.size < desiredSize) {
                val last = members.last()
                val r = last / 4
                val c = last % 4
                val neighbors = listOfNotNull(
                    if (r > 0) (r - 1) * 4 + c else null,
                    if (r < 3) (r + 1) * 4 + c else null,
                    if (c > 0) r * 4 + (c - 1) else null,
                    if (c < 3) r * 4 + (c + 1) else null
                ).filter { !visited[it] }
                if (neighbors.isEmpty()) break
                val pick = neighbors.random(random)
                visited[pick] = true
                members.add(pick)
            }

            val values = members.map { grid[it] }
            val (op, target) = when (members.size) {
                1 -> ' ' to values[0]
                2 -> {
                    val a = maxOf(values[0], values[1])
                    val b = minOf(values[0], values[1])
                    if (a % b == 0 && random.nextInt(3) == 0) {
                        '÷' to (a / b)
                    } else if (random.nextBoolean()) {
                        '-' to (a - b)
                    } else if (random.nextBoolean()) {
                        '×' to (a * b)
                    } else {
                        '+' to (a + b)
                    }
                }
                else -> {
                    if (random.nextBoolean()) {
                        '+' to values.sum()
                    } else {
                        '×' to values.reduce { acc, v -> acc * v }
                    }
                }
            }

            cages.add(KenKenCage(id = cageId, cells = members, operator = op, target = target))
            members.forEach { cellToCage[it] = cageId }
            cageId++
        }

        return KenKenPuzzle(
            size = size,
            solution = grid,
            cages = cages,
            cellToCageId = cellToCage
        )
    }

    fun isKenKenSolved(puzzle: KenKenPuzzle, userValues: List<Int>): Boolean {
        if (userValues.size != 16 || userValues.any { it !in 1..4 }) return false
        for (r in 0 until 4) {
            val rowSet = (0 until 4).map { c -> userValues[r * 4 + c] }.toSet()
            if (rowSet.size != 4) return false
        }
        for (c in 0 until 4) {
            val colSet = (0 until 4).map { r -> userValues[r * 4 + c] }.toSet()
            if (colSet.size != 4) return false
        }
        for (cage in puzzle.cages) {
            val vals = cage.cells.map { userValues[it] }
            val ok = when (cage.operator) {
                ' ' -> vals[0] == cage.target
                '+' -> vals.sum() == cage.target
                '×' -> vals.reduce { acc, v -> acc * v } == cage.target
                '-' -> vals.size == 2 && abs(vals[0] - vals[1]) == cage.target
                '÷' -> {
                    if (vals.size != 2) false
                    else {
                        val hi = maxOf(vals[0], vals[1])
                        val lo = minOf(vals[0], vals[1])
                        lo != 0 && hi % lo == 0 && hi / lo == cage.target
                    }
                }
                else -> false
            }
            if (!ok) return false
        }
        return true
    }

    fun nextGravityBalance(roundIndex: Int, random: Random = Random): GravityBalancePuzzle {
        val leftPositions = listOf(-4, -3, -2, -1)
        val rightPositions = listOf(1, 2, 3, 4)

        // Build a balanced state first, then move 1 or 2 masses to the player's tray!
        while (true) {
            val anchorPos1 = leftPositions.random(random)
            val anchorMass1 = random.nextInt(2, 7)
            val anchorTorque1 = anchorPos1 * anchorMass1 // negative

            val useSecondAnchor = roundIndex >= 1 && random.nextBoolean()
            val anchors = mutableListOf(
                BeamMass(id = 1, massKg = anchorMass1, position = anchorPos1, fixedAnchor = true)
            )
            var currentTorque = anchorTorque1

            if (useSecondAnchor) {
                val p2 = rightPositions.random(random)
                val m2 = random.nextInt(1, 5)
                anchors.add(BeamMass(id = 2, massKg = m2, position = p2, fixedAnchor = true))
                currentTorque += p2 * m2
            }

            if (currentTorque == 0) continue

            // Need player placement(s) whose sum torque == -currentTorque
            val neededTorque = -currentTorque
            val occupied = anchors.mapNotNull { it.position }.toSet()
            val freePositions = ((-4..4).filter { it != 0 && it !in occupied })

            val singleSolutions = freePositions.mapNotNull { pos ->
                if (neededTorque % pos == 0) {
                    val m = neededTorque / pos
                    if (m in 1..9) pos to m else null
                } else null
            }

            if (singleSolutions.isNotEmpty()) {
                val (_, correctMass) = singleSolutions.random(random)
                val tray = mutableListOf(
                    BeamMass(id = 10, massKg = correctMass, position = null, fixedAnchor = false)
                )
                val decoyMasses = (1..8).filter { it != correctMass }.shuffled(random).take(2)
                decoyMasses.forEachIndexed { idx, m ->
                    tray.add(BeamMass(id = 11 + idx, massKg = m, position = null, fixedAnchor = false))
                }
                return GravityBalancePuzzle(
                    anchors = anchors,
                    trayMasses = tray.shuffled(random)
                )
            }
        }
    }

    fun nextOperatorBlitz(roundIndex: Int, random: Random = Random): OperatorBlitzPuzzle {
        val opsList = listOf('+', '-', '×')
        val count = if (roundIndex < 2) 3 else 4
        val nums = MutableList(count) { random.nextInt(2, 10) }
        val chosenOps = MutableList(count - 1) { opsList.random(random) }

        val target = evaluateLeftToRight(nums, chosenOps)
        return OperatorBlitzPuzzle(
            numbers = nums,
            target = target,
            solutionOps = chosenOps
        )
    }

    fun evaluateLeftToRight(numbers: List<Int>, ops: List<Char>): Int {
        if (numbers.isEmpty()) return 0
        var acc = numbers[0]
        for (i in ops.indices) {
            val next = numbers.getOrNull(i + 1) ?: break
            acc = when (ops[i]) {
                '+' -> acc + next
                '-' -> acc - next
                '×' -> acc * next
                '÷' -> if (next != 0 && acc % next == 0) acc / next else return Int.MIN_VALUE
                else -> return Int.MIN_VALUE
            }
        }
        return acc
    }
}
