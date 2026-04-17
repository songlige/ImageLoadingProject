package com.hk.word.largeimageloading

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.InputStream

/**
 * 大图采样解码入口。
 *
 * 思路与《android加载大图策略》第 4 节一致：**显示尺寸决定解码尺寸**。
 * 先用 [BitmapFactory.Options.inJustDecodeBounds] 只读宽高、不占 Bitmap 内存；
 * 再按目标宽高算 [BitmapFactory.Options.inSampleSize]，第二次解码时真正分配像素。
 */
object LargeImageSampler {

    /**
     * 根据原始宽高与期望显示宽高，计算采样倍数 `inSampleSize`。
     *
     * `inSampleSize` 为 2 的幂：长、宽大致各缩小为原来的 `1/inSampleSize`（文档与系统实现均以 2 为步进）。
     * 算法与官方文档示例一致：在仍能覆盖 [reqWidth]/[reqHeight] 的前提下取最大合法倍数，以降低内存与解码耗时。
     *
     * @param srcWidth  图片原始宽度（像素），来自 bounds 解码后的 [BitmapFactory.Options.outWidth]
     * @param srcHeight 图片原始高度（像素），来自 [BitmapFactory.Options.outHeight]
     * @param reqWidth  目标控件或区域允许的最大宽度
     * @param reqHeight 目标控件或区域允许的最大高度
     */
    fun calculateInSampleSize(
        srcWidth: Int,
        srcHeight: Int,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        var inSampleSize = 1
        // 只有原图任一边大于需求时才需要采样，否则保持 1（不缩小）
        if (srcHeight > reqHeight || srcWidth > reqWidth) {
            var halfH = srcHeight / 2
            var halfW = srcWidth / 2
            // 每次翻倍采样倍数，直到“缩小后的半幅”不足以覆盖目标尺寸为止
            while (halfH / inSampleSize >= reqHeight && halfW / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    /**
     * 从资源（如 `drawable`/`mipmap`）按目标尺寸采样解码。
     *
     * 注意：`resId` 若为矢量图（Vector Drawable），[BitmapFactory] 可能无法得到预期位图，适用于 JPG/PNG 等资源。
     *
     * @param reqWidth、[reqHeight] 通常为 ImageView 或 Composable 目标区域像素尺寸，不宜用远大于屏幕的值。
     */
    fun decodeSampledFromResource(
        res: Resources,
        resId: Int,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap? {
        // 第一次：只读边界，outWidth/outHeight 有效，不分配像素
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeResource(res, resId, bounds)
        // 第二次：带上 inSampleSize 完整解码
        val opts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                bounds.outWidth,
                bounds.outHeight,
                reqWidth,
                reqHeight
            )
            inJustDecodeBounds = false
        }
        return BitmapFactory.decodeResource(res, resId, opts)
    }

    /**
     * 从输入流按目标尺寸采样解码（如 `assets` 打开的文件、`FileInputStream` 等）。
     *
     * 流只能顺序读一次边界，因此 [openStream] 会被调用两次：先关第一次流再第二次解码。
     * 若流不支持重复打开，请在外部换用可重置的流或先把数据写入缓存再解码。
     *
     * @param openStream 每次调用应返回一个新的 [InputStream]，供两次解码使用
     */
    fun decodeSampledFromStream(
        openStream: () -> InputStream,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap? {
        val first = openStream()
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeStream(first, null, bounds)
        first.close()

        val opts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                bounds.outWidth,
                bounds.outHeight,
                reqWidth,
                reqHeight
            )
            inJustDecodeBounds = false
        }
        return openStream().use { BitmapFactory.decodeStream(it, null, opts) }
    }
}
