package com.simats.enhancedcyclecareai.ui.components
import com.simats.enhancedcyclecareai.ui.theme.CardSurface

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.simats.enhancedcyclecareai.R
import com.simats.enhancedcyclecareai.domain.media.MediaAsset
import com.simats.enhancedcyclecareai.ui.theme.FieldBorder
import com.simats.enhancedcyclecareai.ui.theme.PrimaryPurple
import com.simats.enhancedcyclecareai.ui.theme.SoftPurpleBg
import com.simats.enhancedcyclecareai.ui.theme.SubtitleMuted
import com.simats.enhancedcyclecareai.ui.theme.TitleDark

@Composable
fun RealisticMediaImage(
    @DrawableRes photoRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    @DrawableRes fallbackRes: Int = R.drawable.photo_ex_stretch_mat,
    contentScale: ContentScale = ContentScale.Crop,
    overlayContent: (@Composable BoxScope.() -> Unit)? = null
) {
    val context = LocalContext.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(SoftPurpleBg)
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(photoRes)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize(),
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SoftPurpleBg),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = PrimaryPurple,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            error = {
                Image(
                    painter = painterResource(id = fallbackRes),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
        overlayContent?.invoke(this)
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VerifiedVideoDemonstrationCard(
    asset: MediaAsset,
    title: String,
    isTamil: Boolean = false,
    autoPlay: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isBuffering by remember(asset) { mutableStateOf(asset.hasEmbeddedVideo) }
    var hasPlaybackError by remember(asset) { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, FieldBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (asset.hasEmbeddedVideo && !hasPlaybackError) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_sparkles),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTamil && asset.videoLabelTa.isNotBlank()) {
                                asset.videoLabelTa
                            } else if (asset.videoLabelEn.isNotBlank()) {
                                asset.videoLabelEn
                            } else {
                                "Real Movement Demonstration"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE8F5E9))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isTamil) "வீடியோ" else "VIDEO DEMO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val exoPlayer = remember(asset, reloadNonce) {
                    val httpFactory = DefaultHttpDataSource.Factory()
                        .setUserAgent("EnhancedCycleCareAI/1.0 (https://github.com/enhancedcyclecareai)")
                    val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
                    ExoPlayer.Builder(context)
                        .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
                        .build()
                        .apply {
                            val mediaUri = when {
                                asset.videoRawRes != null ->
                                    Uri.parse("android.resource://${context.packageName}/${asset.videoRawRes}")
                                !asset.videoStreamUrl.isNullOrBlank() ->
                                    Uri.parse(asset.videoStreamUrl)
                                else -> null
                            }
                            if (mediaUri != null) {
                                setMediaItem(MediaItem.fromUri(mediaUri))
                                repeatMode = Player.REPEAT_MODE_ONE
                                playWhenReady = true
                                prepare()
                            } else {
                                hasPlaybackError = true
                            }
                        }
                }

                var isReady by remember(asset, reloadNonce) { mutableStateOf(false) }

                DisposableEffect(exoPlayer) {
                    val listener = object : Player.Listener {
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            isBuffering = playbackState == Player.STATE_BUFFERING
                            if (playbackState == Player.STATE_READY) {
                                isReady = true
                            }
                        }

                        override fun onPlayerError(error: PlaybackException) {
                            Log.e(
                                "CycleCareVideo",
                                "Playback error for ${asset.videoLabelEn} (raw=${asset.videoRawRes}, url=${asset.videoStreamUrl}): ${error.errorCodeName}",
                                error
                            )
                            isBuffering = false
                            hasPlaybackError = true
                        }
                    }
                    exoPlayer.addListener(listener)
                    onDispose {
                        exoPlayer.removeListener(listener)
                        exoPlayer.release()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            val playerView = LayoutInflater.from(ctx)
                                .inflate(R.layout.view_exercise_player, null, false) as PlayerView
                            playerView.apply {
                                player = exoPlayer
                                useController = true
                                controllerAutoShow = true
                                controllerShowTimeoutMs = 2500
                                setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                                layoutParams = FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }
                        },
                        update = { view -> view.player = exoPlayer },
                        modifier = Modifier.fillMaxSize()
                    )

                    if (!isReady) {
                        RealisticMediaImage(
                            photoRes = asset.photoRes,
                            contentDescription = title,
                            cornerRadius = 12.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (isBuffering) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            } else {
                // Clean honest visual photo + external guide fallback when no embedded clip exists or fails
                RealisticMediaImage(
                    photoRes = asset.photoRes,
                    contentDescription = title,
                    cornerRadius = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f),
                    overlayContent = {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (hasPlaybackError) {
                                    if (isTamil) "வீடியோ ஏற்ற முடியவில்லை · புகைப்பட வழிகாட்டி" else "Video unavailable · Showing verified photo guide"
                                } else {
                                    if (isTamil) "உண்மைப் புகைப்பட வழிகாட்டி" else "Verified Photo & Step Guide"
                                },
                                fontSize = 11.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                )

                if (hasPlaybackError && asset.hasEmbeddedVideo) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            hasPlaybackError = false
                            isBuffering = true
                            reloadNonce++
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PrimaryPurple),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_refresh),
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTamil) "மீண்டும் முயற்சி" else "Retry Embedded Video",
                            fontSize = 12.sp,
                            color = PrimaryPurple
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (asset.externalVideoQuery.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(asset.buildExternalYouTubeSearchUrl())
                                )
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, FieldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_right),
                            contentDescription = null,
                            tint = TitleDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTamil) "YouTube வீடியோ வழிகாட்டி பார்க்க" else "Watch Video Guide on YouTube",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TitleDark
                        )
                    }
                }
                Text(
                    text = asset.attributionText,
                    fontSize = 10.sp,
                    color = SubtitleMuted
                )
            }
        }
    }
}
