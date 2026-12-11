package com.example.codemaster.ui.loops

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.codemaster.data.local.SharedPrefsLoopsProgressStore
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Activity hosting the CodeMaster Loops module (Stages 1 to 5).
 */
class LoopsStageActivity : ComponentActivity() {

    private val stage1ViewModel: LoopsStageViewModel by viewModels {
        LoopsStageViewModel.factory(applicationContext)
    }

    private val stage2ViewModel: LoopsStage2ViewModel by viewModels {
        LoopsStage2ViewModel.factory(applicationContext)
    }

    private val stage3ViewModel: LoopsStage3ViewModel by viewModels {
        LoopsStage3ViewModel.factory(applicationContext)
    }

    private val stage4ViewModel: LoopsStage4ViewModel by viewModels {
        LoopsStage4ViewModel.factory(applicationContext)
    }

    private val stage5ViewModel: LoopsStage5ViewModel by viewModels {
        LoopsStage5ViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val progress = SharedPrefsLoopsProgressStore(applicationContext).loadProgress()
        val requestedStage = intent.getIntExtra(EXTRA_STAGE_NUMBER, -1)
        val defaultStartStage = when {
            requestedStage in 1..5 && requestedStage <= progress.highestUnlockedStage -> requestedStage
            progress.stage1Completed && progress.stage2Completed && progress.stage3Completed &&
                progress.stage4Completed && !progress.stage5Completed && progress.highestUnlockedStage >= 5 -> 5
            progress.stage1Completed && progress.stage2Completed && progress.stage3Completed &&
                !progress.stage4Completed && progress.highestUnlockedStage >= 4 -> 4
            progress.stage1Completed && progress.stage2Completed && !progress.stage3Completed && progress.highestUnlockedStage >= 3 -> 3
            progress.stage1Completed && !progress.stage2Completed && progress.highestUnlockedStage >= 2 -> 2
            else -> 1
        }

        setContent {
            CodeMasterTheme(dynamicColor = false) {
                var activeStage by rememberSaveable { mutableIntStateOf(defaultStartStage) }

                fun openStage(targetStage: Int) {
                    val latest = SharedPrefsLoopsProgressStore(applicationContext).loadProgress()
                    if (targetStage !in 1..5 || targetStage > latest.highestUnlockedStage) return
                    when (targetStage) {
                        1 -> {
                            stage1ViewModel.replayStage()
                            stage1ViewModel.refreshProgress()
                        }

                        2 -> {
                            stage2ViewModel.replayStage()
                            stage2ViewModel.refreshProgress()
                        }

                        3 -> {
                            stage3ViewModel.replayStage()
                            stage3ViewModel.refreshProgress()
                        }

                        4 -> {
                            stage4ViewModel.replayStage()
                            stage4ViewModel.refreshProgress()
                        }

                        5 -> {
                            stage5ViewModel.replayStage()
                            stage5ViewModel.refreshProgress()
                        }
                    }
                    activeStage = targetStage
                }

                when (activeStage) {
                    5 -> LoopsStage5Screen(
                        onHomeClick = { finish() },
                        onSelectStage = ::openStage,
                        viewModel = stage5ViewModel
                    )

                    4 -> LoopsStage4Screen(
                        onHomeClick = { finish() },
                        onSelectStage = ::openStage,
                        onNavigateToStage5 = { openStage(5) },
                        viewModel = stage4ViewModel
                    )

                    3 -> LoopsStage3Screen(
                        onHomeClick = { finish() },
                        onSelectStage = ::openStage,
                        onNavigateToStage4 = { openStage(4) },
                        viewModel = stage3ViewModel
                    )

                    2 -> LoopsStage2Screen(
                        onHomeClick = { finish() },
                        onSelectStage = ::openStage,
                        onNavigateToStage3 = { openStage(3) },
                        viewModel = stage2ViewModel
                    )

                    else -> LoopsStageScreen(
                        onHomeClick = { finish() },
                        onSelectStage = ::openStage,
                        onNavigateToStage2 = { openStage(2) },
                        viewModel = stage1ViewModel
                    )
                }
            }
        }
    }

    companion object {
        const val EXTRA_STAGE_NUMBER = "extra_stage_number"
    }
}
