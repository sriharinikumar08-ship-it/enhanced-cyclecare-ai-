package com.simats.enhancedcyclecareai.ui.components
import com.simats.enhancedcyclecareai.ui.theme.PrivacyCardBorder

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.enhancedcyclecareai.domain.guidance.PoseIllustrationType
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark
import kotlin.math.cos
import kotlin.math.sin

/**
 * Clean, animated pose demonstration canvas rendered directly in Compose.
 * Guarantees reliable offline visual demonstrations without broken/fabricated video URLs.
 */
@Composable
fun ExercisePoseVisualizer(
    poseType: PoseIllustrationType,
    isPlaying: Boolean,
    stepLabel: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "poseDemo")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 1800 else 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "posePhase"
    )
    val phase = if (isPlaying) animPhase else 0.35f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SoftPurpleBg)
            .border(1.dp, PrivacyCardBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val w = size.width
                val h = size.height
                val floorY = h * 0.84f
                val purple = PrimaryPurple
                val deep = Color(0xFF4C1D95)
                val teal = Color(0xFF0F766E)
                val softMat = Color(0xFFD8B4FE)

                // Yoga Mat / Floor Line
                drawLine(
                    color = softMat,
                    start = Offset(w * 0.12f, floorY),
                    end = Offset(w * 0.88f, floorY),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round
                )

                when (poseType) {
                    PoseIllustrationType.WALKING, PoseIllustrationType.MARCHING_STEP -> {
                        val stride = (phase - 0.5f) * 44f
                        val lift = if (poseType == PoseIllustrationType.MARCHING_STEP) phase * 22f else 8f
                        val cx = w * 0.5f
                        val head = Offset(cx, floorY - 102f)
                        val neck = Offset(cx, floorY - 84f)
                        val hip = Offset(cx, floorY - 46f)
                        drawCircle(purple, radius = 14f, center = head)
                        drawLine(deep, neck, hip, strokeWidth = 10f, cap = StrokeCap.Round)
                        // Arms swinging
                        drawLine(teal, neck, Offset(cx - 24f + stride * 0.5f, floorY - 56f), strokeWidth = 7f, cap = StrokeCap.Round)
                        drawLine(purple, neck, Offset(cx + 24f - stride * 0.5f, floorY - 56f), strokeWidth = 7f, cap = StrokeCap.Round)
                        // Front & Back legs
                        drawLine(deep, hip, Offset(cx + stride, floorY - lift), strokeWidth = 9f, cap = StrokeCap.Round)
                        drawLine(purple, hip, Offset(cx - stride, floorY), strokeWidth = 9f, cap = StrokeCap.Round)
                    }

                    PoseIllustrationType.SQUATS_BRIDGES -> {
                        val depth = phase * 24f
                        val cx = w * 0.5f
                        val hip = Offset(cx - 18f - depth * 0.3f, floorY - 46f + depth)
                        val shoulder = Offset(cx + 4f, floorY - 82f + depth * 0.9f)
                        val head = Offset(shoulder.x + 4f, shoulder.y - 17f)
                        val knee = Offset(cx + 16f, floorY - 26f + depth * 0.3f)
                        val ankle = Offset(cx + 8f, floorY)
                        drawCircle(purple, radius = 13f, center = head)
                        drawLine(deep, shoulder, hip, strokeWidth = 10f, cap = StrokeCap.Round)
                        drawLine(teal, shoulder, Offset(cx + 38f, shoulder.y + 4f), strokeWidth = 7f, cap = StrokeCap.Round)
                        drawLine(deep, hip, knee, strokeWidth = 9f, cap = StrokeCap.Round)
                        drawLine(purple, knee, ankle, strokeWidth = 9f, cap = StrokeCap.Round)
                    }

                    PoseIllustrationType.WALL_PUSHUP_ROW -> {
                        val wallX = w * 0.72f
                        drawLine(Color(0xFFC4B5FD), Offset(wallX, h * 0.14f), Offset(wallX, floorY), strokeWidth = 8f)
                        val lean = phase * 18f
                        val foot = Offset(w * 0.36f, floorY)
                        val shoulder = Offset(w * 0.54f + lean, floorY - 72f)
                        val head = Offset(shoulder.x + 8f, shoulder.y - 16f)
                        drawCircle(purple, radius = 12f, center = head)
                        drawLine(deep, foot, shoulder, strokeWidth = 9f, cap = StrokeCap.Round)
                        drawLine(teal, shoulder, Offset(wallX, floorY - 68f), strokeWidth = 7f, cap = StrokeCap.Round)
                    }

                    PoseIllustrationType.BIRD_DOG -> {
                        val cx = w * 0.5f
                        val knee = Offset(cx - 26f, floorY - 2f)
                        val hip = Offset(cx - 26f, floorY - 36f)
                        val shoulder = Offset(cx + 26f, floorY - 38f)
                        val hand = Offset(cx + 26f, floorY - 2f)
                        val ext = 0.5f + phase * 0.5f
                        drawCircle(purple, radius = 12f, center = Offset(shoulder.x + 14f, shoulder.y - 12f))
                        drawLine(deep, hip, shoulder, strokeWidth = 9f, cap = StrokeCap.Round)
                        drawLine(purple, hip, knee, strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(purple, shoulder, hand, strokeWidth = 8f, cap = StrokeCap.Round)
                        // Extended opposite leg & arm
                        drawLine(teal, hip, Offset(cx - 26f - 52f * ext, floorY - 40f), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(teal, shoulder, Offset(cx + 26f + 48f * ext, floorY - 46f), strokeWidth = 7f, cap = StrokeCap.Round)
                    }

                    PoseIllustrationType.LEGS_UP_WALL -> {
                        val wallX = w * 0.72f
                        drawLine(Color(0xFFC4B5FD), Offset(wallX, h * 0.12f), Offset(wallX, floorY), strokeWidth = 8f)
                        val hip = Offset(wallX - 18f, floorY - 8f)
                        val shoulder = Offset(w * 0.32f, floorY - 8f)
                        val head = Offset(w * 0.22f, floorY - 12f)
                        val sway = (phase - 0.5f) * 6f
                        drawCircle(purple, radius = 12f, center = head)
                        drawLine(deep, shoulder, hip, strokeWidth = 10f, cap = StrokeCap.Round)
                        drawLine(teal, hip, Offset(wallX - 12f + sway, h * 0.18f), strokeWidth = 9f, cap = StrokeCap.Round)
                        drawLine(purple, shoulder, Offset(w * 0.32f, floorY - 24f), strokeWidth = 6f, cap = StrokeCap.Round)
                    }

                    PoseIllustrationType.CAT_COW -> {
                        val arch = (phase - 0.5f) * 28f
                        val cx = w * 0.5f
                        val hip = Offset(cx - 28f, floorY - 38f)
                        val shoulder = Offset(cx + 28f, floorY - 38f)
                        val mid = Offset(cx, floorY - 38f - arch)
                        val path = Path().apply {
                            moveTo(hip.x, hip.y)
                            quadraticBezierTo(mid.x, mid.y, shoulder.x, shoulder.y)
                        }
                        drawPath(path, color = deep, style = Stroke(width = 10f, cap = StrokeCap.Round))
                        drawCircle(purple, radius = 12f, center = Offset(shoulder.x + 15f, shoulder.y - 6f + arch * 0.3f))
                        drawLine(purple, hip, Offset(hip.x, floorY), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(teal, shoulder, Offset(shoulder.x, floorY), strokeWidth = 8f, cap = StrokeCap.Round)
                    }

                    PoseIllustrationType.CHILDS_POSE -> {
                        val fold = phase * 6f
                        val hip = Offset(w * 0.34f, floorY - 22f)
                        val knee = Offset(w * 0.44f, floorY - 4f)
                        val head = Offset(w * 0.58f, floorY - 12f + fold * 0.3f)
                        drawLine(deep, hip, Offset(w * 0.25f, floorY - 4f), strokeWidth = 9f, cap = StrokeCap.Round)
                        drawLine(purple, knee, Offset(w * 0.25f, floorY - 4f), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(deep, hip, Offset(head.x - 10f, head.y - 4f), strokeWidth = 10f, cap = StrokeCap.Round)
                        drawCircle(purple, radius = 11f, center = head)
                        drawLine(teal, Offset(head.x - 12f, head.y), Offset(w * 0.76f, floorY - 4f), strokeWidth = 7f, cap = StrokeCap.Round)
                    }

                    PoseIllustrationType.BUTTERFLY, PoseIllustrationType.HIP_STRETCH -> {
                        val cx = w * 0.5f
                        val flap = phase * 10f
                        val hip = Offset(cx, floorY - 14f)
                        val head = Offset(cx, floorY - 68f)
                        drawCircle(purple, radius = 12f, center = head)
                        drawLine(deep, Offset(cx, floorY - 54f), hip, strokeWidth = 10f, cap = StrokeCap.Round)
                        // Knees open wide
                        drawLine(teal, hip, Offset(cx - 38f, floorY - 18f + flap), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(teal, Offset(cx - 38f, floorY - 18f + flap), Offset(cx - 4f, floorY - 4f), strokeWidth = 7f, cap = StrokeCap.Round)
                        drawLine(purple, hip, Offset(cx + 38f, floorY - 18f + flap), strokeWidth = 8f, cap = StrokeCap.Round)
                        drawLine(purple, Offset(cx + 38f, floorY - 18f + flap), Offset(cx + 4f, floorY - 4f), strokeWidth = 7f, cap = StrokeCap.Round)
                    }

                    PoseIllustrationType.BREATHING_CIRCLE, PoseIllustrationType.RELAXATION_SHAVASANA -> {
                        val center = Offset(w * 0.5f, h * 0.45f)
                        val r = 24f + phase * 26f
                        drawCircle(purple.copy(alpha = 0.16f), radius = r + 14f, center = center)
                        drawCircle(teal.copy(alpha = 0.25f), radius = r, center = center)
                        drawCircle(purple, radius = 18f, center = center)
                        // Petal rings
                        for (i in 0 until 6) {
                            val angle = Math.toRadians((i * 60).toDouble() + phase * 25.0)
                            val px = center.x + (r * 0.85f * cos(angle)).toFloat()
                            val py = center.y + (r * 0.85f * sin(angle)).toFloat()
                            drawCircle(Color(0xFFA855F7).copy(alpha = 0.55f), radius = 6f, center = Offset(px, py))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stepLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TitleDark,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (isPlaying) "Guided Animation" else "Pose Preview",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
        }
    }
}
