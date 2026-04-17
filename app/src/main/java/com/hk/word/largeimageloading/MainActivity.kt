package com.hk.word.largeimageloading

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.hk.word.largeimageloading.ui.theme.LargeImageLoadingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LargeImageLoadingTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LargeImageDemoScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

/**
 * 高分辨率示例图（网络）：解码尺寸由 [ImageRequest.size] 约束为屏幕像素，实现「显示尺寸决定解码尺寸」。
 * 本地采样 API 见 [LargeImageSampler]。
 */
private const val SAMPLE_WIDE_IMAGE_URL =
    "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3f/Fronalpstock_big.jpg/4096px-Fronalpstock_big.jpg"

@Composable
fun LargeImageDemoScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dm = context.resources.displayMetrics
    val reqW = dm.widthPixels
    val reqH = dm.heightPixels

    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "大图加载（Coil：按屏幕尺寸解码 + 缓存）",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(SAMPLE_WIDE_IMAGE_URL)
                .size(reqW, reqH)
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "原理：先 bounds 再 inSampleSize → 见 LargeImageSampler（本地文件/资源可用）",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LargeImageDemoPreview() {
    LargeImageLoadingTheme {
        LargeImageDemoScreen()
    }
}
