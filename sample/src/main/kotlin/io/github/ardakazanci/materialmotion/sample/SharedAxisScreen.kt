package io.github.ardakazanci.materialmotion.sample

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.ardakazanci.materialmotion.MaterialMotion
import io.github.ardakazanci.materialmotion.rememberMaterialMotion

/** An onboarding flow, whose steps move along the selected axis. */
@Composable
fun SharedAxisScreen(modifier: Modifier = Modifier) {
    val motion = rememberMaterialMotion()
    var axis by rememberSaveable { mutableStateOf(Axis.X) }
    var step by rememberSaveable { mutableStateOf(OnboardingStep.Account) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AxisPicker(
            selected = axis,
            onSelect = { axis = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
        )
        AnimatedContent(
            targetState = step,
            transitionSpec = { motion.sharedAxis(axis, forward = targetState > initialState) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = "Onboarding step",
        ) { target ->
            StepContent(target)
        }
        StepButtons(
            step = step,
            onStepChange = { step = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        )
    }
}

private enum class Axis(@param:StringRes val label: Int) {
    X(R.string.axis_x),
    Y(R.string.axis_y),
    Z(R.string.axis_z),
}

private fun MaterialMotion.sharedAxis(axis: Axis, forward: Boolean): ContentTransform =
    when (axis) {
        Axis.X -> sharedAxisX(forward)
        Axis.Y -> sharedAxisY(forward)
        Axis.Z -> sharedAxisZ(forward)
    }

private enum class OnboardingStep(
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
) {
    Account(R.string.step_account, R.string.step_account_description),
    Interests(R.string.step_interests, R.string.step_interests_description),
    Notifications(R.string.step_notifications, R.string.step_notifications_description),
    Done(R.string.step_done, R.string.step_done_description);

    val previous: OnboardingStep? get() = entries.getOrNull(ordinal - 1)
    val next: OnboardingStep? get() = entries.getOrNull(ordinal + 1)
}

@Composable
private fun AxisPicker(
    selected: Axis,
    onSelect: (Axis) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier) {
        Axis.entries.forEach { axis ->
            SegmentedButton(
                selected = axis == selected,
                onClick = { onSelect(axis) },
                shape = SegmentedButtonDefaults.itemShape(axis.ordinal, Axis.entries.size),
            ) {
                Text(stringResource(axis.label))
            }
        }
    }
}

@Composable
private fun StepContent(step: OnboardingStep, modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Text(
            text = stringResource(
                R.string.step_counter,
                step.ordinal + 1,
                OnboardingStep.entries.size,
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(step.title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(step.description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun StepButtons(
    step: OnboardingStep,
    onStepChange: (OnboardingStep) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = modifier) {
        OutlinedButton(
            onClick = { step.previous?.let(onStepChange) },
            enabled = step.previous != null,
        ) {
            Text(stringResource(R.string.previous))
        }
        Button(
            onClick = { step.next?.let(onStepChange) },
            enabled = step.next != null,
        ) {
            Text(stringResource(R.string.next))
        }
    }
}
