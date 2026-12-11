package com.example.codemaster.ui.loops

/**
 * Shared pure workspace mutation helpers for structured [LoopProgramBlock] programs
 * used in Stage 2 and Stage 3.
 */
internal object LoopWorkspaceOps {

    fun createBlock(id: Int, type: LoopPaletteBlockType): LoopProgramBlock {
        return when (type) {
            LoopPaletteBlockType.REPEAT -> LoopProgramBlock.RepeatBlock(id = id)
            LoopPaletteBlockType.STEP_FORWARD -> LoopProgramBlock.StepForwardBlock(id = id)
            LoopPaletteBlockType.TURN_RIGHT -> LoopProgramBlock.TurnRightBlock(id = id)
            LoopPaletteBlockType.TURN_LEFT -> LoopProgramBlock.TurnLeftBlock(id = id)
        }
    }

    fun insertBlockAtTarget(
        program: List<LoopProgramBlock>,
        newBlock: LoopProgramBlock,
        target: Stage2InsertTarget,
        insertIndex: Int? = null
    ): List<LoopProgramBlock> {
        return when (target) {
            Stage2InsertTarget.TopLevel -> {
                val mutable = program.toMutableList()
                val idx = (insertIndex ?: mutable.size).coerceIn(0, mutable.size)
                mutable.add(idx, newBlock)
                mutable
            }

            is Stage2InsertTarget.InsideRepeat -> {
                val hasTargetRepeat = program.any {
                    it is LoopProgramBlock.RepeatBlock && it.id == target.repeatBlockId
                }
                if (!hasTargetRepeat || newBlock is LoopProgramBlock.RepeatBlock) {
                    val mutable = program.toMutableList()
                    val idx = (insertIndex ?: mutable.size).coerceIn(0, mutable.size)
                    mutable.add(idx, newBlock)
                    mutable
                } else {
                    program.map { block ->
                        if (block is LoopProgramBlock.RepeatBlock && block.id == target.repeatBlockId) {
                            val mutableBody = block.body.toMutableList()
                            val idx = (insertIndex ?: mutableBody.size).coerceIn(0, mutableBody.size)
                            mutableBody.add(idx, newBlock)
                            block.copy(body = mutableBody)
                        } else {
                            block
                        }
                    }
                }
            }
        }
    }

    fun sanitizeInsertTarget(
        program: List<LoopProgramBlock>,
        target: Stage2InsertTarget
    ): Stage2InsertTarget {
        if (target is Stage2InsertTarget.InsideRepeat) {
            val stillExists = program.any {
                it is LoopProgramBlock.RepeatBlock && it.id == target.repeatBlockId
            }
            if (!stillExists) return Stage2InsertTarget.TopLevel
        }
        return target
    }

    fun findBlockById(program: List<LoopProgramBlock>, id: Int): LoopProgramBlock? {
        for (block in program) {
            if (block.id == id) return block
            if (block is LoopProgramBlock.RepeatBlock) {
                block.body.firstOrNull { it.id == id }?.let { return it }
            }
        }
        return null
    }

    fun removeBlockRecursive(
        program: List<LoopProgramBlock>,
        blockId: Int
    ): List<LoopProgramBlock> {
        return program.mapNotNull { block ->
            when {
                block.id == blockId -> null
                block is LoopProgramBlock.RepeatBlock -> {
                    block.copy(body = removeBlockRecursive(block.body, blockId))
                }

                else -> block
            }
        }
    }

    fun moveBlockRecursive(
        program: List<LoopProgramBlock>,
        blockId: Int,
        delta: Int
    ): List<LoopProgramBlock> {
        val index = program.indexOfFirst { it.id == blockId }
        if (index != -1) {
            val targetIndex = index + delta
            if (targetIndex !in program.indices) return program
            val mutable = program.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(targetIndex, item)
            return mutable
        }
        return program.map { block ->
            if (block is LoopProgramBlock.RepeatBlock) {
                block.copy(body = moveBlockRecursive(block.body, blockId, delta))
            } else {
                block
            }
        }
    }

    fun replaceLeafBlockRecursive(
        program: List<LoopProgramBlock>,
        targetBlockId: Int,
        replacementType: LoopPaletteBlockType
    ): List<LoopProgramBlock> {
        if (replacementType == LoopPaletteBlockType.REPEAT) return program
        return program.map { block ->
            when {
                block.id == targetBlockId && block !is LoopProgramBlock.RepeatBlock -> {
                    createBlock(targetBlockId, replacementType)
                }

                block is LoopProgramBlock.RepeatBlock -> {
                    block.copy(
                        body = replaceLeafBlockRecursive(
                            block.body,
                            targetBlockId,
                            replacementType
                        )
                    )
                }

                else -> block
            }
        }
    }
}
