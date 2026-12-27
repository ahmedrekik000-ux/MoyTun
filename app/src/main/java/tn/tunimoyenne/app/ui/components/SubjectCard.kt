package tn.tunimoyenne.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.tunimoyenne.app.logic.GradeCalculator
import tn.tunimoyenne.app.model.AppLanguage
import tn.tunimoyenne.app.model.FormulaMode
import tn.tunimoyenne.app.model.SubjectDefinition
import tn.tunimoyenne.app.model.SubjectGrades
import tn.tunimoyenne.app.ui.AppStrings
import tn.tunimoyenne.app.ui.localizedSubjectName
import tn.tunimoyenne.app.ui.theme.gradeColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectCard(
    subject: SubjectDefinition,
    grades: SubjectGrades,
    isBacMode: Boolean,
    language: AppLanguage,
    strings: AppStrings,
    onGradesChange: ((SubjectGrades) -> SubjectGrades) -> Unit,
    onFormulaChange: (FormulaMode) -> Unit
) {
    var expanded by rememberSaveable(subject.id) { mutableStateOf(false) }
    val effectiveMode = GradeCalculator.effectiveFormula(subject, grades, isBacMode)
    val average = GradeCalculator.computeSubjectAverage(subject, grades, isBacMode)
    val badgeColor = gradeColor(average)
    val displaySubjectName = localizedSubjectName(subject.id, subject.name, language)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(badgeColor)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displaySubjectName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.marqueeIfOverflow()
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${strings.coeffPrefix} ${GradeCalculator.formatCoeff(subject.coefficient)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (average != null) GradeCalculator.formatGrade(average) else "--",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeColor,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    if (!isBacMode) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FormulaMode.entries.forEach { mode ->
                                val shortName = when (mode) {
                                    FormulaMode.STANDARD -> "DC+2×DS"
                                    FormulaMode.WITH_ORAL_OR_TP -> "${subject.extraLabel}+DC+2×DS"
                                    FormulaMode.DIRECT -> strings.directFormulaShort
                                }
                                val selected = effectiveMode == mode
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier.clickable { onFormulaChange(mode) }
                                ) {
                                    Text(
                                        text = shortName,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (effectiveMode == FormulaMode.DIRECT) {
                        GradeTextField(
                            value = grades.direct,
                            label = if (isBacMode) strings.bacGrade else strings.directAvg,
                            onValueChange = { newVal -> onGradesChange { it.copy(direct = newVal) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GradeTextField(
                                value = grades.dc1,
                                label = strings.dc1,
                                onValueChange = { newVal -> onGradesChange { it.copy(dc1 = newVal) } },
                                modifier = Modifier.weight(1f)
                            )
                            GradeTextField(
                                value = grades.dc2,
                                label = strings.dc2,
                                onValueChange = { newVal -> onGradesChange { it.copy(dc2 = newVal) } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (effectiveMode == FormulaMode.WITH_ORAL_OR_TP) {
                                GradeTextField(
                                    value = grades.extra,
                                    label = subject.extraLabel,
                                    onValueChange = { newVal -> onGradesChange { it.copy(extra = newVal) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            GradeTextField(
                                value = grades.ds,
                                label = strings.synthese,
                                onValueChange = { newVal -> onGradesChange { it.copy(ds = newVal) } },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        val req10 = GradeCalculator.requiredSynthese(subject, grades, 10.0)
                        val req14 = GradeCalculator.requiredSynthese(subject, grades, 14.0)
                        if (req10 != null && req14 != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.targetSynthese,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "10→${formatRequired(req10)} • 14→${formatRequired(req14)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatRequired(value: Double): String = when {
    value <= 0.0 -> "0"
    value > 20.0 -> ">20"
    else -> GradeCalculator.formatGrade(value)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GradeTextField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isValid = GradeCalculator.isValidInput(value)
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()

    TextField(
        value = value,
        onValueChange = { input ->
            onValueChange(GradeCalculator.sanitizeGradeInput(input))
        },
        label = {
            Text(
                text = label,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.marqueeIfOverflow(),
                style = MaterialTheme.typography.labelMedium
            )
        },
        singleLine = true,
        isError = !isValid,
        shape = RoundedCornerShape(14.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusEvent { focusState ->
                if (focusState.isFocused) {
                    scope.launch {
                        delay(180)
                        bringIntoViewRequester.bringIntoView()
                    }
                }
            }
    )
}
