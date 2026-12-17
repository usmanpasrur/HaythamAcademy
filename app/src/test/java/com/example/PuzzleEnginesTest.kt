package com.example

import com.example.game.BeamMass
import com.example.game.GravityBalancePuzzle
import com.example.game.PuzzleGenerators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PuzzleEnginesTest {

    @Test
    fun kenKen4x4_generatesValidSolvableBoard() {
        val random = Random(42)
        val puzzle = PuzzleGenerators.nextKenKen4x4(random)
        assertEquals(16, puzzle.solution.size)
        assertTrue(PuzzleGenerators.isKenKenSolved(puzzle, puzzle.solution))
    }

    @Test
    fun gravityBalance_hasValidBalancingSolution() {
        val random = Random(7)
        repeat(10) { idx ->
            val puzzle = PuzzleGenerators.nextGravityBalance(idx, random)
            val anchorTorque = GravityBalancePuzzle.computeNetTorque(puzzle.anchors)
            val occupied = puzzle.anchors.mapNotNull { it.position }.toSet()
            val freePositions = (-4..4).filter { it != 0 && it !in occupied }
            val canSolve = puzzle.trayMasses.any { trayMass ->
                freePositions.any { pos -> anchorTorque + pos * trayMass.massKg == 0 }
            }
            assertTrue("Round $idx should have a valid single-block torque solution", canSolve)
        }
    }

    @Test
    fun operatorBlitz_evaluatesToTarget() {
        val random = Random(13)
        repeat(10) { idx ->
            val puzzle = PuzzleGenerators.nextOperatorBlitz(idx, random)
            val evaluated = PuzzleGenerators.evaluateLeftToRight(puzzle.numbers, puzzle.solutionOps)
            assertEquals(puzzle.target, evaluated)
        }
    }

    @Test
    fun flashAnzan_matchesRunningSum() {
        val random = Random(99)
        val puzzle = PuzzleGenerators.nextFlashAnzan(3, random)
        assertEquals(puzzle.steps.sum(), puzzle.totalSum)
    }
}
