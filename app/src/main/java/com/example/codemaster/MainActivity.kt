
package com.example.codemaster

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.codemaster.data.local.AuthSessionStore
import com.example.codemaster.ui.auth.SignInActivity
import com.example.codemaster.ui.conditionals.ConditionalsStageActivity
import com.example.codemaster.ui.functions.FunctionsStageActivity
import com.example.codemaster.ui.loops.LoopsStageActivity
import com.example.codemaster.ui.stages.StageSelectionScreen
import com.example.codemaster.ui.theme.CodeMasterTheme
import com.example.codemaster.ui.variables.VariablesStageActivity

/**
 * Main entry activity hosting the Code Master Stage Selection screen.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val playerName = intent.getStringExtra(EXTRA_PLAYER_NAME)

        setContent {
            CodeMasterTheme(dynamicColor = false) {
                StageSelectionScreen(
                    playerName = playerName,
                    onBackClick = {
                        AuthSessionStore(this).clearActiveSession()

                        val intent = Intent(this, SignInActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }

                        startActivity(intent)
                    },
                    onStageSelected = { stage ->
                        when (stage.id) {
                            1 -> startActivity(
                                Intent(this, VariablesStageActivity::class.java)
                            )

                            2 -> startActivity(
                                Intent(this, ConditionalsStageActivity::class.java)
                            )

                            3 -> startActivity(
                                Intent(this, LoopsStageActivity::class.java)
                            )

                            4 -> startActivity(
                                Intent(this, FunctionsStageActivity::class.java)
                            )
                        }
                    }
                )
            }
        }
    }

    companion object {
        const val EXTRA_PLAYER_NAME = "extra_player_name"
    }
}
